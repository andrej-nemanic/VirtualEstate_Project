package si.feri.virtualestate.ui.auth

sealed class LoginValidationResult {
    data object Valid : LoginValidationResult()
    data class Invalid(val emailError: Boolean = false, val passwordError: Boolean = false) :
        LoginValidationResult()
}

object LoginValidator {
    private val EMAIL_REGEX = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")

    fun validate(email: String, password: String): LoginValidationResult {
        val trimmedEmail = email.trim()
        val emailInvalid = trimmedEmail.isEmpty() || !EMAIL_REGEX.matches(trimmedEmail)
        val passwordInvalid = password.isBlank()

        return if (emailInvalid || passwordInvalid) {
            LoginValidationResult.Invalid(
                emailError = emailInvalid,
                passwordError = passwordInvalid
            )
        } else {
            LoginValidationResult.Valid
        }
    }
}
