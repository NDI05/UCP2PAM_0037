package com.nusadataindonesia.ucp2_pam.ui.form

import com.nusadataindonesia.ucp2_pam.core.SnackbarController
import com.nusadataindonesia.ucp2_pam.data.model.DataResult
import com.nusadataindonesia.ucp2_pam.data.model.FailureKind
import com.nusadataindonesia.ucp2_pam.data.model.Hewan
import com.nusadataindonesia.ucp2_pam.data.model.HewanField
import com.nusadataindonesia.ucp2_pam.data.model.StatusTernak
import com.nusadataindonesia.ucp2_pam.domain.FormFieldError
import com.nusadataindonesia.ucp2_pam.domain.JenisPilihan
import com.nusadataindonesia.ucp2_pam.testutil.FakeHewanRepository
import com.nusadataindonesia.ucp2_pam.testutil.MainDispatcherRule
import java.time.LocalDate
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HewanFormViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val today = LocalDate.of(2026, 12, 8)
    private val repository = FakeHewanRepository()
    private val viewModel = HewanFormViewModel(
        repository = repository,
        snackbarController = SnackbarController(),
        mode = FormMode.ADD,
        hewanId = null,
        todayProvider = { today },
    )

    @Test
    fun `tomorrow is rejected before any API call and other fields are kept`() {
        fillValidForm()
        viewModel.onTanggalChange(today.plusDays(1))

        viewModel.submit()

        val state = viewModel.state.value
        assertEquals(FormFieldError.DATE_IN_FUTURE, state.dateError)
        assertFalse(state.isSaving)
        assertEquals("Sapi Lembu", state.nama)
        assertEquals("1000", state.hargaRaw)
        assertNull(repository.lastTambahInput)
    }

    @Test
    fun `today is accepted and sent as the same LocalDate`() =
        runTest(mainDispatcherRule.dispatcher) {
            repository.tambahResult = DataResult.Success(Unit)
            fillValidForm()
            viewModel.onTanggalChange(today)

            viewModel.submit()
            advanceUntilIdle()

            assertEquals(today, repository.lastTambahInput?.tanggalLahir)
            assertNull(viewModel.state.value.dateError)
        }

    @Test
    fun `server date error stays on the date field and keeps all input`() =
        runTest(mainDispatcherRule.dispatcher) {
            repository.tambahResult = DataResult.Failure(
                kind = FailureKind.VALIDATION,
                hewanFieldErrors = mapOf(
                    HewanField.TANGGAL_LAHIR to "Tanggal lahir tidak boleh melewati hari ini",
                ),
            )
            fillValidForm()
            viewModel.onTanggalChange(today)

            viewModel.submit()
            advanceUntilIdle()

            val state = viewModel.state.value
            assertEquals(FormFieldError.DATE_SERVER_REJECTED, state.dateError)
            assertFalse(state.saveFailed)
            assertEquals("Sapi Lembu", state.nama)
            assertEquals("1000", state.hargaRaw)
            assertEquals(today, state.tanggalLahir)
            assertEquals(today, repository.lastTambahInput?.tanggalLahir)
        }

    @Test
    fun `editing maps a server date error to the date field`() =
        runTest(mainDispatcherRule.dispatcher) {
            repository.detailResult = DataResult.Success(hewan())
            val editViewModel = HewanFormViewModel(
                repository = repository,
                snackbarController = SnackbarController(),
                mode = FormMode.EDIT,
                hewanId = "1",
                todayProvider = { today },
            )
            editViewModel.onScreenShown()
            advanceUntilIdle()
            repository.ubahResult = DataResult.Failure(
                kind = FailureKind.VALIDATION,
                hewanFieldErrors = mapOf(
                    HewanField.TANGGAL_LAHIR to "Tanggal lahir tidak boleh melewati hari ini",
                ),
            )

            editViewModel.submit()
            advanceUntilIdle()

            val state = editViewModel.state.value
            assertEquals(FormFieldError.DATE_SERVER_REJECTED, state.dateError)
            assertFalse(state.saveFailed)
            assertEquals("Sapi Lembu", state.nama)
            assertEquals("1", repository.lastUbah?.first)
        }

    @Test
    fun `retrying submit clears a previous server date error`() =
        runTest(mainDispatcherRule.dispatcher) {
            repository.tambahResult = DataResult.Failure(
                kind = FailureKind.VALIDATION,
                hewanFieldErrors = mapOf(
                    HewanField.TANGGAL_LAHIR to "Tanggal lahir tidak boleh melewati hari ini",
                ),
            )
            fillValidForm()
            viewModel.onTanggalChange(today)
            viewModel.submit()
            advanceUntilIdle()
            assertEquals(FormFieldError.DATE_SERVER_REJECTED, viewModel.state.value.dateError)

            repository.tambahResult = DataResult.Success(Unit)
            viewModel.submit()
            advanceUntilIdle()

            assertNull(viewModel.state.value.dateError)
            assertFalse(viewModel.state.value.saveFailed)
        }

    @Test
    fun `changing the date clears a previous date error`() {
        fillValidForm()
        viewModel.onTanggalChange(today.plusDays(1))
        viewModel.submit()
        assertEquals(FormFieldError.DATE_IN_FUTURE, viewModel.state.value.dateError)

        viewModel.onTanggalChange(today)

        assertNull(viewModel.state.value.dateError)
    }

    @Test
    fun `server validation without a date field still uses the general banner`() =
        runTest(mainDispatcherRule.dispatcher) {
            repository.tambahResult = DataResult.Failure(FailureKind.VALIDATION)
            fillValidForm()
            viewModel.onTanggalChange(today)

            viewModel.submit()
            advanceUntilIdle()

            assertTrue(viewModel.state.value.saveFailed)
            assertNull(viewModel.state.value.dateError)
        }

    private fun fillValidForm() {
        viewModel.onNamaChange("Sapi Lembu")
        viewModel.onJenisSelected(JenisPilihan.SAPI)
        viewModel.onHargaChange("1000")
    }

    private fun hewan() = Hewan(
        id = "1",
        nama = "Sapi Lembu",
        jenis = "Sapi",
        harga = 1000L,
        status = StatusTernak.TERSEDIA,
        tanggalLahir = today,
    )
}
