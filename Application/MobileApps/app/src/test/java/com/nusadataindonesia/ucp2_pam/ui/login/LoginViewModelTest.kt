package com.nusadataindonesia.ucp2_pam.ui.login

import com.nusadataindonesia.ucp2_pam.data.SessionEndReason
import com.nusadataindonesia.ucp2_pam.data.SessionManager
import com.nusadataindonesia.ucp2_pam.data.SessionState
import com.nusadataindonesia.ucp2_pam.testutil.FakeHewanRepository
import com.nusadataindonesia.ucp2_pam.testutil.MemorySessionStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginViewModelTest {

    private val store = MemorySessionStore()
    private val sessionManager = SessionManager(store)
    private val viewModel = LoginViewModel(FakeHewanRepository(), sessionManager)

    @Test
    fun `registration success prefills email clears password and starts no session`() {
        viewModel.onEmailChange("lama@example.invalid")
        viewModel.onPasswordChange("lama12345")

        viewModel.onRegistrationSucceeded(" Baru@Example.invalid ")

        val state = viewModel.state.value
        assertEquals("baru@example.invalid", state.email)
        assertEquals("", state.password)
        assertFalse(state.passwordVisible)
        assertTrue(state.registrationSucceeded)
        assertEquals(SessionState.Unauthenticated(SessionEndReason.NONE), sessionManager.state.value)
        assertEquals(null, store.stored)
    }

    @Test
    fun `editing email clears the registration success notice`() {
        viewModel.onRegistrationSucceeded("baru@example.invalid")

        viewModel.onEmailChange("baru@example.invalid")

        assertFalse(viewModel.state.value.registrationSucceeded)
    }
}
