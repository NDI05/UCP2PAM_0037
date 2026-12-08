package com.nusadataindonesia.ucp2_pam.domain

import com.nusadataindonesia.ucp2_pam.data.model.Hewan
import com.nusadataindonesia.ucp2_pam.data.model.StatusTernak
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchFilterTest {

    private val items = listOf(
        hewan("1", "Sapi Lembu", "Sapi"),
        hewan("2", "Kambing Bima", "Kambing"),
        hewan("3", "Domba Garut", "Domba"),
        hewan("4", "Sapi Brahman", "Sapi"),
    )

    @Test
    fun `blank query returns all items`() {
        assertEquals(items, SearchFilter.filter(items, ""))
        assertEquals(items, SearchFilter.filter(items, "   "))
    }

    @Test
    fun `query matches name case insensitively`() {
        val result = SearchFilter.filter(items, "sapi")
        assertEquals(listOf("1", "4"), result.map { it.id })
    }

    @Test
    fun `query matches type and ignores surrounding whitespace`() {
        val result = SearchFilter.filter(items, "  kAmBiNg  ")
        assertEquals(listOf("2"), result.map { it.id })
    }

    @Test
    fun `unknown query returns empty list`() {
        assertTrue(SearchFilter.filter(items, "kerbau").isEmpty())
    }

    private fun hewan(id: String, nama: String, jenis: String) = Hewan(
        id = id,
        nama = nama,
        jenis = jenis,
        harga = 1_000_000L,
        status = StatusTernak.TERSEDIA,
        tanggalLahir = LocalDate.of(2024, 1, 1),
    )
}
