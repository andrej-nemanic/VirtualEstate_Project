package si.feri.virtualestate.ui.auth

import java.net.URI

sealed class LoginValidationResult {
    data object Valid : LoginValidationResult()
    data class Invalid(
        val serverUrlError: Boolean = false,
        val emailError: Boolean = false,
        val passwordError: Boolean = false
    ) : LoginValidationResult()
}

object LoginValidator {
    private val EMAIL_REGEX = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")

    fun isValidServerUrl(serverUrl: String): Boolean {
        val trimmed = serverUrl.trim()
        if (trimmed.isEmpty()) return false
        return try {
            val uri = URI(trimmed)
            val scheme = uri.scheme?.lowercase()
            (scheme == "http" || scheme == "https") && !uri.host.isNullOrBlank()
        } catch (_: Exception) {
            false
        }
    }

    fun validate(email: String, password: String, serverUrl: String? = null): LoginValidationResult {
        val serverInvalid = serverUrl != null && !isValidServerUrl(serverUrl)
        val trimmedEmail = email.trim()
        val emailInvalid = trimmedEmail.isEmpty() || !EMAIL_REGEX.matches(trimmedEmail)
        val passwordInvalid = password.isBlank()

        return if (serverInvalid || emailInvalid || passwordInvalid) {
            LoginValidationResult.Invalid(
                serverUrlError = serverInvalid,
                emailError = emailInvalid,
                passwordError = passwordInvalid
            )
        } else {
            LoginValidationResult.Valid
        }
    }
}
