package com.nusadataindonesia.ucp2_pam.data

import com.nusadataindonesia.ucp2_pam.data.model.DataResult
import com.nusadataindonesia.ucp2_pam.data.model.FailureKind
import com.nusadataindonesia.ucp2_pam.data.model.HewanInput
import com.nusadataindonesia.ucp2_pam.data.model.StatusTernak
import java.time.LocalDate
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DemoHewanRepositoryTest {

    private val repository = DemoHewanRepository()

    @Test
    fun `demo login accepts only fixture credentials`() = runTest {
        val success = repository.login("  PETUGAS@ternakku.id ", "ternakku2026")
        assertTrue(success is DataResult.Success)

        val wrongPassword = repository.login("petugas@ternakku.id", "salah")
        assertEquals(DataResult.Failure(FailureKind.INVALID_CREDENTIALS), wrongPassword)
    }

    @Test
    fun `catalog starts with fixtures`() = runTest {
        val result = repository.getDaftar()
        require(result is DataResult.Success)
        assertEquals(4, result.data.size)
        assertEquals("Sapi Lembu", result.data.first().nama)
    }

    @Test
    fun `add prepends item and assigns next id`() = runTest {
        val created = repository.tambah(input("Domba Priangan"))
        assertTrue(created is DataResult.Success)

        val result = repository.getDaftar()
        require(result is DataResult.Success)
        assertEquals(5, result.data.size)
        val added = result.data.first()
        assertEquals("5", added.id)
        assertEquals("Domba Priangan", added.nama)
    }

    @Test
    fun `add then detail edit and delete round trip`() = runTest {
        repository.tambah(input("Domba Priangan"))

        val detail = repository.getDetail("5")
        require(detail is DataResult.Success)
        assertEquals(StatusTernak.TERSEDIA, detail.data.status)

        val updated = repository.ubah(
            "5",
            input("Domba Garut Baru").copy(
                status = StatusTernak.TERJUAL,
                tanggalLahir = LocalDate.of(2025, 1, 2),
            ),
        )
        assertTrue(updated is DataResult.Success)

        val afterUpdate = repository.getDetail("5")
        require(afterUpdate is DataResult.Success)
        assertEquals("Domba Garut Baru", afterUpdate.data.nama)
        assertEquals(StatusTernak.TERJUAL, afterUpdate.data.status)
        assertEquals(LocalDate.of(2025, 1, 2), afterUpdate.data.tanggalLahir)

        val deleted = repository.hapus("5")
        assertTrue(deleted is DataResult.Success)
        assertEquals(
            DataResult.Failure(FailureKind.NOT_FOUND),
            repository.getDetail("5"),
        )
    }

    @Test
    fun `unknown id is not found`() = runTest {
        assertEquals(
            DataResult.Failure(FailureKind.NOT_FOUND),
            repository.getDetail("tidak-ada"),
        )
        assertEquals(
            DataResult.Failure(FailureKind.NOT_FOUND),
            repository.ubah("tidak-ada", input("X")),
        )
        assertEquals(
            DataResult.Failure(FailureKind.NOT_FOUND),
            repository.hapus("tidak-ada"),
        )
    }

    private fun input(nama: String) = HewanInput(
        nama = nama,
        jenis = "Domba",
        harga = 5_000_000L,
        status = StatusTernak.TERSEDIA,
        tanggalLahir = null,
    )
}
