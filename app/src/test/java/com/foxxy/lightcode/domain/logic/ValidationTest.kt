package com.foxxy.lightcode.domain.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidationTest {

    @Test
    fun validUsernameIsAccepted() {
        assertNull(Validation.usernameError("foxxy_dev"))
        assertNull(Validation.usernameError("LightCode2026"))
    }

    @Test
    fun invalidUsernamesAreRejected() {
        assertEquals("USERNAME_EMPTY", Validation.usernameError("   "))
        assertEquals("USERNAME_FORMAT", Validation.usernameError("ab"))
        assertEquals("USERNAME_FORMAT", Validation.usernameError("nama dengan spasi"))
        assertEquals("USERNAME_FORMAT", Validation.usernameError("user@mail"))
    }

    @Test
    fun validEmailIsAccepted() {
        assertNull(Validation.emailError("mzakifarel@gmail.com"))
    }

    @Test
    fun invalidEmailIsRejected() {
        assertEquals("EMAIL_EMPTY", Validation.emailError(""))
        assertEquals("EMAIL_FORMAT", Validation.emailError("bukan-email"))
        assertEquals("EMAIL_FORMAT", Validation.emailError("a@b"))
    }

    @Test
    fun passwordRequiresLengthLetterAndDigit() {
        assertEquals("PASSWORD_SHORT", Validation.passwordError("abc1"))
        assertEquals("PASSWORD_NO_DIGIT", Validation.passwordError("password"))
        assertEquals("PASSWORD_NO_LETTER", Validation.passwordError("12345678"))
        assertNull(Validation.passwordError("LightCode2026"))
    }

    @Test
    fun passwordStrengthRisesWithComplexity() {
        assertEquals(0, Validation.passwordStrength("abc"))
        assertEquals(1, Validation.passwordStrength("abcdefgh"))
        assertEquals(5, Validation.passwordStrength("LightCode#2026"))
        assertTrue(Validation.passwordStrength("LightCode#2026") > Validation.passwordStrength("abcdefgh"))
    }
}
