package com.nusadataindonesia.ucp2_pam.data.model

sealed interface DataResult<out T> {
    data class Success<T>(val data: T) : DataResult<T>
    data class Failure(val kind: FailureKind) : DataResult<Nothing>
}

enum class FailureKind {
    NETWORK,
    UNAUTHORIZED,
    INVALID_CREDENTIALS,
    NOT_FOUND,
    UNAVAILABLE,
    SERVER,
}
