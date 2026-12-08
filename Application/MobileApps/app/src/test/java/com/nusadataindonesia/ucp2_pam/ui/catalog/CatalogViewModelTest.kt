package com.nusadataindonesia.ucp2_pam.ui.catalog

import com.nusadataindonesia.ucp2_pam.data.SessionManager
import com.nusadataindonesia.ucp2_pam.data.model.DataResult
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CatalogViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var sessionManager: SessionManager
    private lateinit var repository: FakeHewanRepository
    private lateinit var viewModel: CatalogViewModel

    @Before
    fun setUp() {
        sessionManager = SessionManager(
            MemorySessionStore(LoginSession("token-a", "a@example.invalid")),
        )
        repository = FakeHewanRepository()
        viewModel = CatalogViewModel(repository, sessionManager)
    }

    @Test
    fun `account switch clears old catalog and search before loading the new owner`() =
        runTest(mainDispatcherRule.dispatcher) {
            repository.daftarResult = DataResult.Success(listOf(hewan("a", "Sapi A")))
            viewModel.onScreenShown()
            advanceUntilIdle()
            viewModel.onQueryChange("Sapi A")
            assertEquals(listOf("a"), viewModel.state.value.items.map { it.id })

            repository.daftarResult = DataResult.Success(listOf(hewan("b", "Kambing B")))
            sessionManager.onLoggedIn(LoginSession("token-b", "b@example.invalid"))
            advanceUntilIdle()

            val state = viewModel.state.value
            assertEquals(listOf("b"), state.items.map { it.id })
            assertEquals("", state.query)
            assertFalse(state.hasSearch)
            assertTrue(state.hasLoadedOnce)
            assertEquals(2, repository.daftarCalls)
        }

    @Test
    fun `logout clears items and query without keeping old catalog state`() =
        runTest(mainDispatcherRule.dispatcher) {
            repository.daftarResult = DataResult.Success(listOf(hewan("a", "Sapi A")))
            viewModel.onScreenShown()
            advanceUntilIdle()
            viewModel.onQueryChange("Sapi")

            sessionManager.logout()
            advanceUntilIdle()

            val state = viewModel.state.value
            assertTrue(state.items.isEmpty())
            assertEquals("", state.query)
            assertFalse(state.hasLoadedOnce)
            assertFalse(state.isLoading)
            assertEquals(1, repository.daftarCalls)
        }

    private fun hewan(id: String, nama: String) = Hewan(
        id = id,
        nama = nama,
        jenis = "Sapi",
        harga = 1_000_000L,
        status = StatusTernak.TERSEDIA,
        tanggalLahir = LocalDate.of(2024, 1, 1),
    )
}
