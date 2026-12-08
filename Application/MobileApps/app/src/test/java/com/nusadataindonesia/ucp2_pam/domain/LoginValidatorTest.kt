package com.nusadataindonesia.ucp2_pam.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginValidatorTest {

    @Test
    fun `valid emails pass`() {
        assertTrue(LoginValidator.isEmailValid("petugas@ternakku.id"))
        assertTrue(LoginValidator.isEmailValid("a+b@example.co.id"))
        assertTrue(LoginValidator.isEmailValid("  admin@example.com  "))
    }

    @Test
    fun `invalid emails fail`() {
        assertFalse(LoginValidator.isEmailValid(""))
        assertFalse(LoginValidator.isEmailValid("bukan-email"))
        assertFalse(LoginValidator.isEmailValid("a@b"))
        assertFalse(LoginValidator.isEmailValid("a@.com"))
        assertFalse(LoginValidator.isEmailValid("a b@c.com"))
        assertFalse(LoginValidator.isEmailValid("@example.com"))
    }

    @Test
    fun `password only has to be filled`() {
        assertFalse(LoginValidator.isPasswordValid(""))
        assertTrue(LoginValidator.isPasswordValid("x"))
    }
}
