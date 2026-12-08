package com.nusadataindonesia.ucp2_pam.ui.detail

import com.nusadataindonesia.ucp2_pam.core.SnackbarController
import com.nusadataindonesia.ucp2_pam.data.SessionManager
import com.nusadataindonesia.ucp2_pam.data.model.DataResult
import com.nusadataindonesia.ucp2_pam.data.model.FailureKind
import com.nusadataindonesia.ucp2_pam.data.model.Hewan
import com.nusadataindonesia.ucp2_pam.data.model.LoginSession
import com.nusadataindonesia.ucp2_pam.data.model.StatusTernak
import com.nusadataindonesia.ucp2_pam.testutil.FakeHewanRepository
import com.nusadataindonesia.ucp2_pam.testutil.MainDispatcherRule
import com.nusadataindonesia.ucp2_pam.testutil.MemorySessionStore
import java.time.LocalDate
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var sessionManager: SessionManager
    private lateinit var repository: FakeHewanRepository
    private lateinit var viewModel: DetailViewModel

    @Before
    fun setUp() {
        sessionManager = SessionManager(
            MemorySessionStore(LoginSession("token-a", "a@example.invalid")),
        )
        repository = FakeHewanRepository()
        viewModel = DetailViewModel(
            repository = repository,
            snackbarController = SnackbarController(),
            sessionManager = sessionManager,
            hewanId = "1",
        )
    }

    @Test
    fun `account switch clears previous detail and shows not found for another owner`() =
        runTest(mainDispatcherRule.dispatcher) {
            repository.detailResult = DataResult.Success(
                hewan("Sapi milik A"),
            )
            viewModel.onScreenShown()
            advanceUntilIdle()
            assertEquals("Sapi milik A", viewModel.state.value.hewan?.nama)

            repository.detailResult = DataResult.Failure(FailureKind.NOT_FOUND)
            sessionManager.onLoggedIn(LoginSession("token-b", "b@example.invalid"))
            advanceUntilIdle()

            val state = viewModel.state.value
            assertNull(state.hewan)
            assertTrue(state.isNotFound)
            assertFalse(state.loadFailed)
            assertTrue(state.hasLoadedOnce)
            assertEquals(2, repository.detailCalls)
        }

    @Test
    fun `logout clears detail state`() = runTest(mainDispatcherRule.dispatcher) {
        repository.detailResult = DataResult.Success(hewan("Sapi milik A"))
        viewModel.onScreenShown()
        advanceUntilIdle()

        sessionManager.logout()
        advanceUntilIdle()

        val state = viewModel.state.value
        assertNull(state.hewan)
        assertFalse(state.isNotFound)
        assertFalse(state.hasLoadedOnce)
        assertFalse(state.isLoading)
    }

    private fun hewan(nama: String) = Hewan(
        id = "1",
        nama = nama,
        jenis = "Sapi",
        harga = 1_000_000L,
        status = StatusTernak.TERSEDIA,
        tanggalLahir = LocalDate.of(2024, 1, 1),
    )
}
