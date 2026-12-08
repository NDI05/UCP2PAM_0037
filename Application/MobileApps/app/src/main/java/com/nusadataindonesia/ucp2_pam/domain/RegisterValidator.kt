package com.nusadataindonesia.ucp2_pam.domain

import java.nio.charset.StandardCharsets
import java.util.Locale

enum class UsernameError {
    EMPTY,
    TOO_SHORT,
    TOO_LONG,
    CONTAINS_WHITESPACE,
}

enum class EmailError {
    EMPTY,
    TOO_LONG,
    INVALID,
}

enum class PasswordError {
    EMPTY,
    TOO_SHORT,
    TOO_LONG,
}

enum class ConfirmationError {
    EMPTY,
    MISMATCH,
}

data class RegisterValidation(
    val usernameError: UsernameError? = null,
    val emailError: EmailError? = null,
    val passwordError: PasswordError? = null,
    val confirmationError: ConfirmationError? = null,
) {
    val isValid: Boolean
        get() = usernameError == null &&
            emailError == null &&
            passwordError == null &&
            confirmationError == null
}

/**
 * Validasi lokal kontrak registrasi: username setelah trim 3–255 karakter tanpa
 * whitespace, email valid dan dikirim lowercase, kata sandi 8–72 byte UTF-8,
 * serta konfirmasi yang identik dengan kata sandi.
 */
object RegisterValidator {
    const val USERNAME_MIN_LENGTH = 3
    const val USERNAME_MAX_LENGTH = 255
    const val EMAIL_MAX_LENGTH = 255
    const val PASSWORD_MIN_BYTES = 8
    const val PASSWORD_MAX_BYTES = 72

    fun validate(
        username: String,
        email: String,
        password: String,
        confirmation: String,
    ): RegisterValidation = RegisterValidation(
        usernameError = validateUsername(username),
        emailError = validateEmail(email),
        passwordError = validatePassword(password),
        confirmationError = validateConfirmation(password, confirmation),
    )

    fun validateUsername(username: String): UsernameError? {
        val trimmed = username.trim()
        return when {
            trimmed.isEmpty() -> UsernameError.EMPTY
            trimmed.length < USERNAME_MIN_LENGTH -> UsernameError.TOO_SHORT
            trimmed.length > USERNAME_MAX_LENGTH -> UsernameError.TOO_LONG
            trimmed.any { it.isWhitespace() } -> UsernameError.CONTAINS_WHITESPACE
            else -> null
        }
    }

    fun validateEmail(email: String): EmailError? {
        val trimmed = email.trim()
        return when {
            trimmed.isEmpty() -> EmailError.EMPTY
            trimmed.length > EMAIL_MAX_LENGTH -> EmailError.TOO_LONG
            !LoginValidator.isEmailValid(trimmed) -> EmailError.INVALID
            else -> null
        }
    }

    fun validatePassword(password: String): PasswordError? {
        val bytes = passwordByteLength(password)
        return when {
            password.isEmpty() -> PasswordError.EMPTY
            bytes < PASSWORD_MIN_BYTES -> PasswordError.TOO_SHORT
            bytes > PASSWORD_MAX_BYTES -> PasswordError.TOO_LONG
            else -> null
        }
    }

    fun validateConfirmation(password: String, confirmation: String): ConfirmationError? = when {
        confirmation.isEmpty() -> ConfirmationError.EMPTY
        confirmation != password -> ConfirmationError.MISMATCH
        else -> null
    }

    fun normalizeUsername(username: String): String = username.trim()

    fun normalizeEmail(email: String): String = email.trim().lowercase(Locale.ROOT)

    fun passwordByteLength(password: String): Int =
        password.toByteArray(StandardCharsets.UTF_8).size
}
