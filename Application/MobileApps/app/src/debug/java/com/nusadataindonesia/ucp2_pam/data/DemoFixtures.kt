package com.nusadataindonesia.ucp2_pam.data

import com.nusadataindonesia.ucp2_pam.data.model.Hewan
import com.nusadataindonesia.ucp2_pam.data.model.StatusTernak
import java.time.LocalDate

/** Fixture eksklusif build debug. Tidak dipakai pada build release. */
object DemoFixtures {
    const val USERNAME = "petugas"
    const val EMAIL = "petugas@ternakku.id"
    const val PASSWORD = "ternakku2026"

    fun hewan(): List<Hewan> = listOf(
        Hewan(
            id = "1",
            nama = "Sapi Lembu",
            jenis = "Sapi",
            harga = 18_500_000L,
            status = StatusTernak.TERSEDIA,
            tanggalLahir = LocalDate.of(2024, 8, 12),
        ),
        Hewan(
            id = "2",
            nama = "Kambing Bima",
            jenis = "Kambing",
            harga = 3_200_000L,
            status = StatusTernak.TERJUAL,
            tanggalLahir = LocalDate.of(2023, 11, 5),
        ),
        Hewan(
            id = "3",
            nama = "Domba Garut",
            jenis = "Domba",
            harga = 4_750_000L,
            status = StatusTernak.TERSEDIA,
            tanggalLahir = LocalDate.of(2024, 2, 20),
        ),
        Hewan(
            id = "4",
            nama = "Sapi Brahman",
            jenis = "Sapi",
            harga = 22_000_000L,
            status = StatusTernak.TERSEDIA,
            tanggalLahir = null,
        ),
    )
}
