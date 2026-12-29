package si.feri.virtualestate.network

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.net.InetSocketAddress

class VirtualEstateApiClientTest {

    private class InMemorySessionStorage : SessionStorage {
        private var session: UserSession? = null
        private var serverUrl: String? = null
        override fun loadSession(): UserSession? = session
        override fun saveSession(session: UserSession) { this.session = session }
        override fun clearSession() { session = null }
        override fun loadServerBaseUrl(): String? = serverUrl
        override fun saveServerBaseUrl(url: String) { serverUrl = url }
    }

    private lateinit var server: HttpServer
    private lateinit var baseUrl: String
    private lateinit var sessionManager: SessionManager
    private lateinit var apiClient: VirtualEstateApiClient

    @Before
    fun setUp() {
        server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.start()
        baseUrl = "http://127.0.0.1:${server.address.port}"

        sessionManager = SessionManager(InMemorySessionStorage())
        sessionManager.updateServerBaseUrl(baseUrl)
        apiClient = VirtualEstateApiClient(
            sessionManager = sessionManager,
            enableHttpLogging = false,
            ioDispatcher = Dispatchers.Unconfined
        )
    }

    @After
    fun tearDown() {
        server.stop(0)
    }

    private fun respondJson(exchange: HttpExchange, status: Int, json: String) {
        val bytes = json.toByteArray(Charsets.UTF_8)
        exchange.responseHeaders.add("Content-Type", "application/json; charset=utf-8")
        exchange.sendResponseHeaders(status, bytes.size.toLong())
        exchange.responseBody.use { it.write(bytes) }
    }

    @Test
    fun loginSuccessParsesTokenUserAndPersistsSession() = runBlocking {
        var receivedMethod = ""
        var receivedBody = ""
        var receivedAuthHeader: String? = "not-checked"

        server.createContext("/api/users/login") { exchange ->
            receivedMethod = exchange.requestMethod
            receivedAuthHeader = exchange.requestHeaders.getFirst("Authorization")
            receivedBody = exchange.requestBody.bufferedReader(Charsets.UTF_8).readText()
            respondJson(
                exchange,
                200,
                """{"message":"Uspešna prijava","token":"jwt-abc","user":{"id":"42","name":"Andrej","email":"andrej@feri.um.si","isAdmin":true}}"""
            )
        }

        val result = apiClient.login("andrej@feri.um.si", "geslo123", "$baseUrl/api/")

        assertTrue(result is ApiResult.Success)
        val session = (result as ApiResult.Success).data
        assertEquals("POST", receivedMethod)
        assertNull(receivedAuthHeader)
        assertTrue(receivedBody.contains("\"email\":\"andrej@feri.um.si\""))
        assertEquals("jwt-abc", session.token)
        assertEquals("Andrej", session.user.name)
        assertTrue(session.user.isAdmin)
        assertEquals("jwt-abc", sessionManager.currentToken)
        assertEquals(baseUrl, sessionManager.serverBaseUrl.value)
    }

    @Test
    fun loginInvalidCredentialsReturnsBackendMessageWithoutTriggeringSessionExpiry() = runBlocking {
        server.createContext("/api/users/login") { exchange ->
            respondJson(exchange, 401, """{"message":"Napačna e-pošta ali geslo."}""")
        }

        val result = apiClient.login("wrong@feri.um.si", "badpass")

        assertTrue(result is ApiResult.Error)
        val error = result as ApiResult.Error
        assertEquals(401, error.statusCode)
        assertEquals("Napačna e-pošta ali geslo.", error.message)
        assertFalse(sessionManager.isLoggedIn)
        assertNull(sessionManager.sessionExpiredNotice.value)
    }

    @Test
    fun loginRateLimitedReturns429Message() = runBlocking {
        server.createContext("/api/users/login") { exchange ->
            respondJson(
                exchange,
                429,
                """{"message":"Preveč prijavnih poskusov, poskusi znova čez 15 minut."}"""
            )
        }

        val result = apiClient.login("user@feri.um.si", "geslo")

        assertTrue(result is ApiResult.Error)
        val error = result as ApiResult.Error
        assertEquals(429, error.statusCode)
        assertEquals("Preveč prijavnih poskusov, poskusi znova čez 15 minut.", error.message)
    }

    @Test
    fun fetchCurrentUserAttachesBearerTokenAndUpdatesUser() = runBlocking {
        sessionManager.saveSession(
            UserSession(
                token = "valid-jwt",
                user = UserDto(id = "42", name = "Old", email = "old@feri.um.si", isAdmin = false)
            )
        )

        var receivedAuthHeader: String? = null
        server.createContext("/api/users/me") { exchange ->
            receivedAuthHeader = exchange.requestHeaders.getFirst("Authorization")
            respondJson(
                exchange,
                200,
                """{"id":"42","name":"Andrej Nemanič","email":"andrej@feri.um.si","isAdmin":true}"""
            )
        }

        val result = apiClient.fetchCurrentUser()

        assertTrue(result is ApiResult.Success)
        assertEquals("Bearer valid-jwt", receivedAuthHeader)
        assertEquals("Andrej Nemanič", sessionManager.session.value?.user?.name)
        assertTrue(sessionManager.session.value?.user?.isAdmin == true)
    }

    @Test
    fun unauthorizedResponseOnProtectedEndpointExpiresSession() = runBlocking {
        sessionManager.saveSession(
            UserSession(
                token = "expired-jwt",
                user = UserDto(id = "42", name = "Andrej", email = "andrej@feri.um.si")
            )
        )

        server.createContext("/api/users/me") { exchange ->
            respondJson(exchange, 401, """{"message":"Neveljaven žeton."}""")
        }

        val result = apiClient.fetchCurrentUser()

        assertTrue(result is ApiResult.Error)
        assertEquals(401, (result as ApiResult.Error).statusCode)
        assertFalse(sessionManager.isLoggedIn)
        assertEquals(SessionManager.SESSION_EXPIRED_MESSAGE, sessionManager.sessionExpiredNotice.value)
    }

    @Test
    fun checkHealthParsesStatusAndDatabase() = runBlocking {
        server.createContext("/health") { exchange ->
            respondJson(
                exchange,
                200,
                """{"status":"ok","uptime":123.4,"database":"connected","timestamp":"2026-12-29T18:00:00Z"}"""
            )
        }

        val result = apiClient.checkHealth()

        assertTrue(result is ApiResult.Success)
        val health = (result as ApiResult.Success).data
        assertEquals("ok", health.status)
        assertEquals("connected", health.database)
    }

    @Test
    fun postJsonSendsAuthenticatedJsonPayload() = runBlocking {
        sessionManager.saveSession(
            UserSession(
                token = "sensor-jwt",
                user = UserDto(id = "42", name = "Andrej", email = "andrej@feri.um.si")
            )
        )

        var receivedAuth: String? = null
        var receivedContentType: String? = null
        var receivedBody = ""

        server.createContext("/api/events") { exchange ->
            receivedAuth = exchange.requestHeaders.getFirst("Authorization")
            receivedContentType = exchange.requestHeaders.getFirst("Content-Type")
            receivedBody = exchange.requestBody.bufferedReader(Charsets.UTF_8).readText()
            respondJson(exchange, 201, """{"ok":true}""")
        }

        val payload = """{"topic":"environment/noise","value":54.2}"""
        val result = apiClient.postJson("/api/events", payload)

        assertTrue(result is ApiResult.Success)
        assertEquals("Bearer sensor-jwt", receivedAuth)
        assertTrue(receivedContentType?.startsWith("application/json") == true)
        assertEquals(payload, receivedBody)
    }
}
