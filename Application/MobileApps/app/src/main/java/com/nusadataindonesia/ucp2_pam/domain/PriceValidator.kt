package com.nusadataindonesia.ucp2_pam.domain

sealed interface PriceResult {
    data object Empty : PriceResult
    data object InvalidFormat : PriceResult
    data object NotPositive : PriceResult
    data object TooLarge : PriceResult
    data class Valid(val value: Long) : PriceResult
}

object PriceValidator {
    /** Batas atas mengikuti kolom INTEGER pada model backend. */
    const val MAX_HARGA: Long = Int.MAX_VALUE.toLong()

    fun validate(raw: String): PriceResult {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return PriceResult.Empty
        if (trimmed.any { it !in '0'..'9' }) return PriceResult.InvalidFormat
        val value = trimmed.toLongOrNull() ?: return PriceResult.TooLarge
        return when {
            value <= 0L -> PriceResult.NotPositive
            value > MAX_HARGA -> PriceResult.TooLarge
            else -> PriceResult.Valid(value)
        }
    }
}
