package si.feri.virtualestate.network

import android.content.Context
import android.content.SharedPreferences

interface SessionStorage {
    fun loadSession(): UserSession?
    fun saveSession(session: UserSession)
    fun clearSession()
    fun loadServerBaseUrl(): String?
    fun saveServerBaseUrl(url: String)
}

class SharedPreferencesSessionStorage(context: Context) : SessionStorage {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun loadSession(): UserSession? {
        val token = prefs.getString(KEY_TOKEN, null)?.takeIf { it.isNotBlank() } ?: return null
        val id = prefs.getString(KEY_USER_ID, null)?.takeIf { it.isNotBlank() } ?: return null
        val name = prefs.getString(KEY_USER_NAME, null).orEmpty()
        val email = prefs.getString(KEY_USER_EMAIL, null).orEmpty()
        val isAdmin = prefs.getBoolean(KEY_USER_IS_ADMIN, false)

        return UserSession(
            token = token,
            user = UserDto(
                id = id,
                name = name,
                email = email,
                isAdmin = isAdmin
            )
        )
    }

    override fun saveSession(session: UserSession) {
        prefs.edit()
            .putString(KEY_TOKEN, session.token)
            .putString(KEY_USER_ID, session.user.id)
            .putString(KEY_USER_NAME, session.user.name)
            .putString(KEY_USER_EMAIL, session.user.email)
            .putBoolean(KEY_USER_IS_ADMIN, session.user.isAdmin)
            .apply()
    }

    override fun clearSession() {
        prefs.edit()
            .remove(KEY_TOKEN)
            .remove(KEY_USER_ID)
            .remove(KEY_USER_NAME)
            .remove(KEY_USER_EMAIL)
            .remove(KEY_USER_IS_ADMIN)
            .apply()
    }

    override fun loadServerBaseUrl(): String? =
        prefs.getString(KEY_SERVER_URL, null)?.takeIf { it.isNotBlank() }

    override fun saveServerBaseUrl(url: String) {
        prefs.edit().putString(KEY_SERVER_URL, url).apply()
    }

    companion object {
        private const val PREFS_NAME = "virtual_estate_session"
        private const val KEY_TOKEN = "auth_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_IS_ADMIN = "user_is_admin"
        private const val KEY_SERVER_URL = "server_base_url"
    }
}
