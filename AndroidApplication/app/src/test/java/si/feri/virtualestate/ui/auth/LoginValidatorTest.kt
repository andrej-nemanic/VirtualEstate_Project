package si.feri.virtualestate.ui.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginValidatorTest {

    @Test
    fun validCredentialsPassValidation() {
        val result = LoginValidator.validate("andrej@feri.um.si", "secret123")
        assertEquals(LoginValidationResult.Valid, result)
    }

    @Test
    fun emptyEmailAndPasswordReturnBothErrors() {
        val result = LoginValidator.validate("   ", "")
        assertTrue(result is LoginValidationResult.Invalid)
        result as LoginValidationResult.Invalid
        assertTrue(result.emailError)
        assertTrue(result.passwordError)
    }

    @Test
    fun malformedEmailReturnsOnlyEmailError() {
        val result = LoginValidator.validate("not-an-email", "secret123")
        assertTrue(result is LoginValidationResult.Invalid)
        result as LoginValidationResult.Invalid
        assertTrue(result.emailError)
        assertFalse(result.passwordError)
    }

    @Test
    fun blankPasswordReturnsOnlyPasswordError() {
        val result = LoginValidator.validate("user@example.com", "   ")
        assertTrue(result is LoginValidationResult.Invalid)
        result as LoginValidationResult.Invalid
        assertFalse(result.emailError)
        assertTrue(result.passwordError)
    }
}
