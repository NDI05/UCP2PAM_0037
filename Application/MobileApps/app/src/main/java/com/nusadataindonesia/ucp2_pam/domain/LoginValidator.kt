package com.nusadataindonesia.ucp2_pam.domain

object LoginValidator {
    private val emailPattern =
        Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)+$")

    fun isEmailValid(email: String): Boolean = emailPattern.matches(email.trim())

    fun isPasswordValid(password: String): Boolean = password.isNotEmpty()
}
