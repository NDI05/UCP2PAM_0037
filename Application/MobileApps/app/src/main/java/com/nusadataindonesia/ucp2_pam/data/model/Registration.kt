package com.nusadataindonesia.ucp2_pam.data.model

data class RegisteredAccount(
    val id: String,
    val username: String,
    val email: String,
)

enum class RegisterField {
    USERNAME,
    EMAIL,
    PASSWORD,
    CONFIRMATION,
}
