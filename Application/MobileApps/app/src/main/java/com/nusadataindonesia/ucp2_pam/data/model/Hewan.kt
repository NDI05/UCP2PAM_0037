package com.nusadataindonesia.ucp2_pam.data.model

import java.time.LocalDate

/** Nilai status pada kontrak wire backend. */
enum class StatusTernak(val wireValue: String) {
    TERSEDIA("tersedia"),
    TERJUAL("terjual");

    companion object {
        fun fromWire(value: String?): StatusTernak =
            entries.firstOrNull { it.wireValue.equals(value?.trim(), ignoreCase = true) } ?: TERSEDIA
    }
}

data class Hewan(
    val id: String,
    val nama: String,
    val jenis: String,
    val harga: Long,
    val status: StatusTernak,
    val tanggalLahir: LocalDate?,
)

data class HewanInput(
    val nama: String,
    val jenis: String,
    val harga: Long,
    val status: StatusTernak,
    val tanggalLahir: LocalDate?,
)

/** Field payload hewan yang dapat ditolak server dan perlu ditandai di formulir. */
enum class HewanField {
    TANGGAL_LAHIR,
}

data class LoginSession(
    val token: String,
    val email: String,
)
