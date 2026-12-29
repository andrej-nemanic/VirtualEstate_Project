package si.feri.virtualestate.network

import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

class VirtualEstateApiClient(
    private val sessionManager: SessionManager,
    enableHttpLogging: Boolean = false,
    private val gson: Gson = Gson(),
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    customClient: OkHttpClient? = null
) {

    val okHttpClient: OkHttpClient = customClient ?: OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor(sessionManager))
        .apply {
            if (enableHttpLogging) {
                addInterceptor(
                    HttpLoggingInterceptor().apply {
                        level = HttpLoggingInterceptor.Level.BASIC
                    }
                )
            }
        }
        .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .build()

    suspend fun login(
        email: String,
        password: String,
        baseUrlOverride: String? = null
    ): ApiResult<UserSession> = withContext(ioDispatcher) {
        val baseUrl = resolveBaseUrl(baseUrlOverride)
        val payload = gson.toJson(LoginRequest(email.trim(), password))
        val request = Request.Builder()
            .url("$baseUrl/api/users/login")
            .post(payload.toRequestBody(JSON_MEDIA_TYPE))
            .header("Accept", "application/json")
            .build()

        executeRequest(request) { bodyText ->
            val parsed = parseJson<LoginResponse>(bodyText)
                ?: return@executeRequest ApiResult.Error("Neveljaven odgovor strežnika ob prijavi.")

            val token = parsed.token?.takeIf { it.isNotBlank() }
                ?: return@executeRequest ApiResult.Error("Strežnik ni vrnil avtentikacijskega žetona.")

            val user = parsed.user
                ?: return@executeRequest ApiResult.Error("Strežnik ni vrnil podatkov o uporabniku.")

            if (!baseUrlOverride.isNullOrBlank()) {
                sessionManager.updateServerBaseUrl(baseUrl)
            }
            val userSession = UserSession(token = token, user = user)
            sessionManager.saveSession(userSession)
            ApiResult.Success(userSession)
        }
    }

    suspend fun fetchCurrentUser(): ApiResult<UserDto> = withContext(ioDispatcher) {
        val baseUrl = resolveBaseUrl(null)
        val request = Request.Builder()
            .url("$baseUrl/api/users/me")
            .get()
            .header("Accept", "application/json")
            .build()

        executeRequest(request) { bodyText ->
            val user = parseJson<UserDto>(bodyText)
                ?: return@executeRequest ApiResult.Error("Neveljaven odgovor strežnika za profil uporabnika.")
            sessionManager.updateUser(user)
            ApiResult.Success(user)
        }
    }

    suspend fun checkHealth(baseUrlOverride: String? = null): ApiResult<HealthResponse> =
        withContext(ioDispatcher) {
            val baseUrl = resolveBaseUrl(baseUrlOverride)
            val request = Request.Builder()
                .url("$baseUrl/health")
                .get()
                .header("Accept", "application/json")
                .build()

            executeRequest(request) { bodyText ->
                val health = parseJson<HealthResponse>(bodyText)
                    ?: return@executeRequest ApiResult.Error("Neveljaven odgovor strežnika (/health).")
                ApiResult.Success(health)
            }
        }

    /**
     * Reusable authenticated JSON POST helper for publishing sensor readings,
     * digital-twin events, and simulated measurements in upcoming tasks.
     */
    suspend fun postJson(
        path: String,
        jsonBody: String,
        baseUrlOverride: String? = null
    ): ApiResult<String> = withContext(ioDispatcher) {
        val baseUrl = resolveBaseUrl(baseUrlOverride)
        val normalizedPath = if (path.startsWith("/")) path else "/$path"
        val request = Request.Builder()
            .url("$baseUrl$normalizedPath")
            .post(jsonBody.toRequestBody(JSON_MEDIA_TYPE))
            .header("Accept", "application/json")
            .build()

        executeRequest(request) { bodyText ->
            ApiResult.Success(bodyText)
        }
    }

    private fun resolveBaseUrl(override: String?): String {
        val raw = override?.takeIf { it.isNotBlank() } ?: sessionManager.serverBaseUrl.value
        return SessionManager.normalizeBaseUrl(raw)
    }

    private inline fun <T> executeRequest(
        request: Request,
        onSuccess: (String) -> ApiResult<T>
    ): ApiResult<T> {
        return try {
            okHttpClient.newCall(request).execute().use { response ->
                val bodyText = response.body?.string().orEmpty()
                if (response.isSuccessful) {
                    onSuccess(bodyText)
                } else {
                    ApiResult.Error(
                        message = extractErrorMessage(response, bodyText),
                        statusCode = response.code
                    )
                }
            }
        } catch (e: SocketTimeoutException) {
            ApiResult.Error(
                message = "Časovna omejitev povezave s strežnikom je potekla.",
                isNetworkError = true
            )
        } catch (e: UnknownHostException) {
            ApiResult.Error(
                message = "Strežnika ni mogoče najti. Preverite naslov strežnika in internetno povezavo.",
                isNetworkError = true
            )
        } catch (e: ConnectException) {
            ApiResult.Error(
                message = "Povezava s strežnikom ni uspela. Preverite, ali strežnik teče.",
                isNetworkError = true
            )
        } catch (e: IllegalArgumentException) {
            ApiResult.Error(
                message = "Neveljaven naslov strežnika.",
                isNetworkError = false
            )
        } catch (e: IOException) {
            ApiResult.Error(
                message = e.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: "Omrežna napaka pri komunikaciji s strežnikom.",
                isNetworkError = true
            )
        }
    }

    private fun extractErrorMessage(response: Response, bodyText: String): String {
        val parsed = parseJson<ApiErrorResponse>(bodyText)?.message?.trim()
        if (!parsed.isNullOrEmpty()) return parsed

        return when (response.code) {
            400 -> "Neveljavna zahteva (HTTP 400)."
            401 -> "Neveljavni prijavni podatki ali potekla seja (HTTP 401)."
            403 -> "Dostop zavrnjen (HTTP 403)."
            404 -> "Zahtevana končna točka ne obstaja (HTTP 404)."
            429 -> "Preveč poskusov. Poskusite znova pozneje."
            in 500..599 -> "Napaka na strežniku (HTTP ${response.code})."
            else -> "Napaka strežnika (HTTP ${response.code})."
        }
    }

    private inline fun <reified T> parseJson(bodyText: String): T? {
        if (bodyText.isBlank()) return null
        return try {
            gson.fromJson(bodyText, T::class.java)
        } catch (_: JsonSyntaxException) {
            null
        }
    }

    companion object {
        private const val TIMEOUT_SECONDS = 15L
        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
    }
}
