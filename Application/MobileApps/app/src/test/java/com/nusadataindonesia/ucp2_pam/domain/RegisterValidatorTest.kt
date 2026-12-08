package com.nusadataindonesia.ucp2_pam.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RegisterValidatorTest {

    @Test
    fun `valid registration passes all fields`() {
        val validation = RegisterValidator.validate(
            username = "  petugasbaru  ",
            email = "  Petugas@TernakKu.id ",
            password = "rahasia123",
            confirmation = "rahasia123",
        )

        assertTrue(validation.isValid)
        assertNull(validation.usernameError)
        assertNull(validation.emailError)
        assertNull(validation.passwordError)
        assertNull(validation.confirmationError)
    }

    @Test
    fun `username is trimmed and limited to three through 255 characters without whitespace`() {
        assertNull(RegisterValidator.validateUsername("abc"))
        assertNull(RegisterValidator.validateUsername("  abc  "))
        assertNull(RegisterValidator.validateUsername("a".repeat(255)))

        assertEquals(UsernameError.EMPTY, RegisterValidator.validateUsername("   "))
        assertEquals(UsernameError.TOO_SHORT, RegisterValidator.validateUsername("ab"))
        assertEquals(UsernameError.TOO_LONG, RegisterValidator.validateUsername("a".repeat(256)))
        assertEquals(
            UsernameError.CONTAINS_WHITESPACE,
            RegisterValidator.validateUsername("petugas ternak"),
        )
        assertEquals(
            UsernameError.CONTAINS_WHITESPACE,
            RegisterValidator.validateUsername("petugas\tternak"),
        )
    }

    @Test
    fun `email is trimmed capped at 255 characters and normalized to lowercase`() {
        val suffix = "@example.invalid"
        val maxEmail = "a".repeat(RegisterValidator.EMAIL_MAX_LENGTH - suffix.length) + suffix
        val tooLongEmail = "a".repeat(RegisterValidator.EMAIL_MAX_LENGTH - suffix.length + 1) + suffix

        assertEquals(255, maxEmail.length)
        assertNull(RegisterValidator.validateEmail(maxEmail))
        assertEquals(EmailError.TOO_LONG, RegisterValidator.validateEmail(tooLongEmail))
        assertNull(RegisterValidator.validateEmail("petugas@ternakku.id"))
        assertNull(RegisterValidator.validateEmail("  a+b@example.co.id  "))
        assertEquals(EmailError.EMPTY, RegisterValidator.validateEmail("   "))
        assertEquals(EmailError.INVALID, RegisterValidator.validateEmail("bukan-email"))
        assertEquals(EmailError.INVALID, RegisterValidator.validateEmail("a@b"))

        assertEquals("petugas@ternakku.id", RegisterValidator.normalizeEmail("  PETUGAS@TernakKu.id "))
        assertEquals("PetugasBaru", RegisterValidator.normalizeUsername("  PetugasBaru  "))
    }

    @Test
    fun `password uses the eight through 72 utf8 byte range`() {
        assertNull(RegisterValidator.validatePassword("abcdefgh"))
        assertNull(RegisterValidator.validatePassword("a".repeat(72)))
        assertNull(RegisterValidator.validatePassword("é".repeat(4)))
        assertNull(RegisterValidator.validatePassword("😀".repeat(18)))
        assertNull(RegisterValidator.validatePassword("  abcdef  "))

        assertEquals(PasswordError.EMPTY, RegisterValidator.validatePassword(""))
        assertEquals(PasswordError.TOO_SHORT, RegisterValidator.validatePassword("abcdefg"))
        assertEquals(PasswordError.TOO_SHORT, RegisterValidator.validatePassword("  abc  "))
        assertEquals(PasswordError.TOO_SHORT, RegisterValidator.validatePassword("é".repeat(3)))
        assertEquals(PasswordError.TOO_LONG, RegisterValidator.validatePassword("a".repeat(73)))
        assertEquals(PasswordError.TOO_LONG, RegisterValidator.validatePassword("é".repeat(37)))
        assertEquals(PasswordError.TOO_LONG, RegisterValidator.validatePassword("😀".repeat(19)))
        assertEquals(8, RegisterValidator.passwordByteLength("é".repeat(4)))
        assertEquals(10, RegisterValidator.passwordByteLength("  abcdef  "))
    }

    @Test
    fun `confirmation must be filled and match the password`() {
        assertNull(RegisterValidator.validateConfirmation("rahasia123", "rahasia123"))
        assertEquals(
            ConfirmationError.EMPTY,
            RegisterValidator.validateConfirmation("rahasia123", ""),
        )
        assertEquals(
            ConfirmationError.MISMATCH,
            RegisterValidator.validateConfirmation("rahasia123", "rahasia124"),
        )
    }

    @Test
    fun `empty form reports every field and is invalid`() {
        val validation = RegisterValidator.validate("", "", "", "")

        assertFalse(validation.isValid)
        assertEquals(UsernameError.EMPTY, validation.usernameError)
        assertEquals(EmailError.EMPTY, validation.emailError)
        assertEquals(PasswordError.EMPTY, validation.passwordError)
        assertEquals(ConfirmationError.EMPTY, validation.confirmationError)
    }
}
