package si.feri.virtualestate.network

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionManagerTest {

    private class InMemorySessionStorage(
        private var storedSession: UserSession? = null,
        private var storedUrl: String? = null
    ) : SessionStorage {
        override fun loadSession(): UserSession? = storedSession
        override fun saveSession(session: UserSession) { storedSession = session }
        override fun clearSession() { storedSession = null }
        override fun loadServerBaseUrl(): String? = storedUrl
        override fun saveServerBaseUrl(url: String) { storedUrl = url }
    }

    @Test
    fun loadsInitialSessionAndDefaultServerUrl() {
        val storage = InMemorySessionStorage()
        val manager = SessionManager(storage)

        assertFalse(manager.isLoggedIn)
        assertNull(manager.currentToken)
        assertEquals(SessionManager.DEFAULT_SERVER_URL, manager.serverBaseUrl.value)
    }

    @Test
    fun saveAndClearSessionUpdatesStorageAndState() {
        val storage = InMemorySessionStorage()
        val manager = SessionManager(storage)
        val user = UserDto(id = "u1", name = "Andrej", email = "andrej@feri.um.si", isAdmin = true)
        val session = UserSession(token = "jwt-123", user = user)

        manager.saveSession(session)

        assertTrue(manager.isLoggedIn)
        assertEquals("jwt-123", manager.currentToken)
        assertEquals(session, storage.loadSession())

        manager.clearSession()

        assertFalse(manager.isLoggedIn)
        assertNull(manager.currentToken)
        assertNull(storage.loadSession())
    }

    @Test
    fun expireSessionIgnoresStaleTokenAndExpiresMatchingToken() {
        val storage = InMemorySessionStorage()
        val manager = SessionManager(storage)
        val user = UserDto(id = "u1", name = "Andrej", email = "andrej@feri.um.si")
        manager.saveSession(UserSession(token = "active-token", user = user))

        manager.expireSession("old-token")
        assertTrue(manager.isLoggedIn)
        assertNull(manager.sessionExpiredNotice.value)

        manager.expireSession("active-token")
        assertFalse(manager.isLoggedIn)
        assertEquals(SessionManager.SESSION_EXPIRED_MESSAGE, manager.sessionExpiredNotice.value)

        manager.consumeSessionExpiredNotice()
        assertNull(manager.sessionExpiredNotice.value)
    }

    @Test
    fun normalizeBaseUrlStripsTrailingSlashesAndApiSuffix() {
        assertEquals("http://10.0.2.2:3000", SessionManager.normalizeBaseUrl("http://10.0.2.2:3000/"))
        assertEquals("http://10.0.2.2:3000", SessionManager.normalizeBaseUrl("  http://10.0.2.2:3000/api/  "))
        assertEquals("https://example.com", SessionManager.normalizeBaseUrl("https://example.com/API"))
    }
}
