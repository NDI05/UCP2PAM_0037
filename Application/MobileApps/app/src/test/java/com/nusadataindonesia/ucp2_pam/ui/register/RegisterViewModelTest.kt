package com.nusadataindonesia.ucp2_pam.ui.register

import com.nusadataindonesia.ucp2_pam.data.model.DataResult
import com.nusadataindonesia.ucp2_pam.data.model.FailureKind
import com.nusadataindonesia.ucp2_pam.data.model.RegisterField
import com.nusadataindonesia.ucp2_pam.data.model.RegisteredAccount
import com.nusadataindonesia.ucp2_pam.domain.ConfirmationError
import com.nusadataindonesia.ucp2_pam.domain.EmailError
import com.nusadataindonesia.ucp2_pam.domain.PasswordError
import com.nusadataindonesia.ucp2_pam.domain.UsernameError
import com.nusadataindonesia.ucp2_pam.testutil.FakeHewanRepository
import com.nusadataindonesia.ucp2_pam.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RegisterViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeHewanRepository()
    private val viewModel = RegisterViewModel(repository)

    @Test
    fun `success emits registered email and clears password without a session`() =
        runTest(mainDispatcherRule.dispatcher) {
            fillValidForm()
            repository.registerResult = DataResult.Success(
                RegisteredAccount(
                    id = "2",
                    username = "petugasbaru",
                    email = "baru@example.invalid",
                ),
            )

            viewModel.submit()
            advanceUntilIdle()

            assertEquals(
                RegisterEvent.Registered("baru@example.invalid"),
                viewModel.events.first(),
            )
            val state = viewModel.state.value
            assertFalse(state.isSubmitting)
            assertEquals("", state.password)
            assertEquals("", state.confirmation)
            assertEquals("petugasbaru", state.username)
            assertEquals("baru@example.invalid", state.email)
            assertNull(state.banner)
            assertEquals(
                Triple("petugasbaru", "baru@example.invalid", "rahasia123"),
                repository.lastRegister,
            )
        }

    @Test
    fun `invalid input reports every field and never calls the repository`() =
        runTest(mainDispatcherRule.dispatcher) {
            viewModel.submit()
            advanceUntilIdle()

            val state = viewModel.state.value
            assertEquals(UsernameError.EMPTY, state.usernameError)
            assertEquals(EmailError.EMPTY, state.emailError)
            assertEquals(PasswordError.EMPTY, state.passwordError)
            assertEquals(ConfirmationError.EMPTY, state.confirmationError)
            assertEquals(0, repository.registerCalls)
            assertFalse(state.isSubmitting)
        }

    @Test
    fun `duplicate account shows a specific banner and keeps all input`() =
        runTest(mainDispatcherRule.dispatcher) {
            fillValidForm()
            repository.registerResult = DataResult.Failure(FailureKind.DUPLICATE)

            viewModel.submit()
            advanceUntilIdle()

            val state = viewModel.state.value
            assertEquals(RegisterBanner.DUPLICATE, state.banner)
            assertEquals("petugasbaru", state.username)
            assertEquals("baru@example.invalid", state.email)
            assertEquals("rahasia123", state.password)
            assertEquals("rahasia123", state.confirmation)
            assertFalse(state.isSubmitting)
        }

    @Test
    fun `connection failure shows connection banner and keeps all input`() =
        runTest(mainDispatcherRule.dispatcher) {
            fillValidForm()
            repository.registerResult = DataResult.Failure(FailureKind.NETWORK)

            viewModel.submit()
            advanceUntilIdle()

            val state = viewModel.state.value
            assertEquals(RegisterBanner.CONNECTION, state.banner)
            assertEquals("petugasbaru", state.username)
            assertEquals("baru@example.invalid", state.email)
            assertEquals("rahasia123", state.password)
            assertFalse(state.isSubmitting)
        }

    @Test
    fun `server side validation marks the fields returned by the API`() =
        runTest(mainDispatcherRule.dispatcher) {
            fillValidForm()
            repository.registerResult = DataResult.Failure(
                kind = FailureKind.VALIDATION,
                fieldErrors = mapOf(
                    RegisterField.EMAIL to "Format email salah",
                    RegisterField.PASSWORD to "Kata sandi minimal 8 karakter",
                ),
            )

            viewModel.submit()
            advanceUntilIdle()

            val state = viewModel.state.value
            assertEquals(
                setOf(RegisterField.EMAIL, RegisterField.PASSWORD),
                state.serverFieldErrors,
            )
            assertNull(state.banner)
            assertEquals("baru@example.invalid", state.email)
            assertEquals("rahasia123", state.password)
        }

    @Test
    fun `validation without a form field shows the general banner`() =
        runTest(mainDispatcherRule.dispatcher) {
            fillValidForm()
            repository.registerResult = DataResult.Failure(FailureKind.VALIDATION)

            viewModel.submit()
            advanceUntilIdle()

            val state = viewModel.state.value
            assertEquals(RegisterBanner.VALIDATION, state.banner)
            assertEquals(emptySet<RegisterField>(), state.serverFieldErrors)
            assertEquals("baru@example.invalid", state.email)
        }

    @Test
    fun `double submit sends only one request`() = runTest(mainDispatcherRule.dispatcher) {
        fillValidForm()
        repository.registerDelayMillis = 1_000

        viewModel.submit()
        viewModel.submit()
        advanceUntilIdle()

        assertEquals(1, repository.registerCalls)
        assertFalse(viewModel.state.value.isSubmitting)
    }

    private fun fillValidForm() {
        viewModel.onUsernameChange("petugasbaru")
        viewModel.onEmailChange("baru@example.invalid")
        viewModel.onPasswordChange("rahasia123")
        viewModel.onConfirmationChange("rahasia123")
    }
}
