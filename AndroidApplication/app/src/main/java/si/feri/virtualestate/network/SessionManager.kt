package si.feri.virtualestate.network

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SessionManager(private val storage: SessionStorage) {

    private val _session = MutableStateFlow(storage.loadSession())
    val session: StateFlow<UserSession?> = _session.asStateFlow()

    private val _serverBaseUrl = MutableStateFlow(
        storage.loadServerBaseUrl()?.let(::normalizeBaseUrl) ?: DEFAULT_SERVER_URL
    )
    val serverBaseUrl: StateFlow<String> = _serverBaseUrl.asStateFlow()

    private val _sessionExpiredNotice = MutableStateFlow<String?>(null)
    val sessionExpiredNotice: StateFlow<String?> = _sessionExpiredNotice.asStateFlow()

    val currentToken: String?
        get() = _session.value?.token

    val isLoggedIn: Boolean
        get() = _session.value != null

    fun saveSession(session: UserSession) {
        storage.saveSession(session)
        _sessionExpiredNotice.value = null
        _session.value = session
    }

    fun updateUser(user: UserDto) {
        val current = _session.value ?: return
        saveSession(current.copy(user = user))
    }

    fun clearSession() {
        storage.clearSession()
        _sessionExpiredNotice.value = null
        _session.value = null
    }

    /**
     * Clears the active session only if the rejected token still matches the current token,
     * preventing a delayed 401 from an older request from logging out a newer session.
     */
    fun expireSession(rejectedToken: String) {
        if (_session.value?.token != rejectedToken) return
        storage.clearSession()
        _session.value = null
        _sessionExpiredNotice.value = SESSION_EXPIRED_MESSAGE
    }

    fun consumeSessionExpiredNotice() {
        _sessionExpiredNotice.value = null
    }

    fun updateServerBaseUrl(rawUrl: String): String {
        val normalized = normalizeBaseUrl(rawUrl)
        storage.saveServerBaseUrl(normalized)
        _serverBaseUrl.value = normalized
        return normalized
    }

    companion object {
        const val DEFAULT_SERVER_URL = "http://68.210.138.100:3000"
        const val EMULATOR_SERVER_URL = "http://10.0.2.2:3000"
        const val SESSION_EXPIRED_MESSAGE = "Seja je potekla. Prosimo, prijavite se znova."

        fun normalizeBaseUrl(rawUrl: String): String {
            var cleaned = rawUrl.trim().trimEnd('/')
            if (cleaned.endsWith("/api", ignoreCase = true)) {
                cleaned = cleaned.dropLast(4).trimEnd('/')
            }
            return cleaned
        }
    }
}
