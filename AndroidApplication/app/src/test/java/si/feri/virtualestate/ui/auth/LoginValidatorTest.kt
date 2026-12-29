package si.feri.virtualestate.ui.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginValidatorTest {

    @Test
    fun validCredentialsAndServerUrlPassValidation() {
        val result = LoginValidator.validate(
            email = "andrej@feri.um.si",
            password = "secret123",
            serverUrl = "http://68.210.138.100:3000"
        )
        assertEquals(LoginValidationResult.Valid, result)
    }

    @Test
    fun emptyEmailAndPasswordReturnBothErrors() {
        val result = LoginValidator.validate("   ", "")
        assertTrue(result is LoginValidationResult.Invalid)
        result as LoginValidationResult.Invalid
        assertFalse(result.serverUrlError)
        assertTrue(result.emailError)
        assertTrue(result.passwordError)
    }

    @Test
    fun malformedEmailReturnsOnlyEmailError() {
        val result = LoginValidator.validate("not-an-email", "secret123", "https://api.example.com")
        assertTrue(result is LoginValidationResult.Invalid)
        result as LoginValidationResult.Invalid
        assertFalse(result.serverUrlError)
        assertTrue(result.emailError)
        assertFalse(result.passwordError)
    }

    @Test
    fun blankPasswordReturnsOnlyPasswordError() {
        val result = LoginValidator.validate("user@example.com", "   ", "http://10.0.2.2:3000")
        assertTrue(result is LoginValidationResult.Invalid)
        result as LoginValidationResult.Invalid
        assertFalse(result.serverUrlError)
        assertFalse(result.emailError)
        assertTrue(result.passwordError)
    }

    @Test
    fun invalidServerUrlReturnsServerUrlError() {
        val result = LoginValidator.validate("user@example.com", "secret123", "ftp://invalid")
        assertTrue(result is LoginValidationResult.Invalid)
        result as LoginValidationResult.Invalid
        assertTrue(result.serverUrlError)
        assertFalse(result.emailError)
        assertFalse(result.passwordError)
    }

    @Test
    fun isValidServerUrlChecksSchemeAndHost() {
        assertTrue(LoginValidator.isValidServerUrl("http://10.0.2.2:3000"))
        assertTrue(LoginValidator.isValidServerUrl("https://virtualestate.feri.um.si"))
        assertFalse(LoginValidator.isValidServerUrl(""))
        assertFalse(LoginValidator.isValidServerUrl("68.210.138.100:3000"))
        assertFalse(LoginValidator.isValidServerUrl("http://"))
    }
}
