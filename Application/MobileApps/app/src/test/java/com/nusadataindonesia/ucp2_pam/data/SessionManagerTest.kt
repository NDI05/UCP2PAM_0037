package com.nusadataindonesia.ucp2_pam.data

import com.nusadataindonesia.ucp2_pam.data.model.LoginSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionManagerTest {

    @Test
    fun `stored token restores authenticated session`() {
        val store = FakeSessionStore(token = "existing", email = "petugas@ternakku.id")
        val manager = SessionManager(store)
        val state = manager.state.value
        assertTrue(state is SessionState.Authenticated)
        assertEquals("existing", manager.token)
        assertEquals(
            "petugas@ternakku.id",
            (state as SessionState.Authenticated).session.email,
        )
    }

    @Test
    fun `missing token starts unauthenticated without reason`() {
        val manager = SessionManager(FakeSessionStore())
        assertEquals(SessionState.Unauthenticated(SessionEndReason.NONE), manager.state.value)
        assertNull(manager.token)
    }

    @Test
    fun `login saves session`() {
        val store = FakeSessionStore()
        val manager = SessionManager(store)
        manager.onLoggedIn(LoginSession("token-1", "petugas@ternakku.id"))

        assertEquals("token-1", manager.token)
        assertEquals("token-1", store.token)
        assertEquals("petugas@ternakku.id", store.email)
        assertTrue(manager.state.value is SessionState.Authenticated)
    }

    @Test
    fun `logout clears session and reports logged out`() {
        val store = FakeSessionStore(token = "token-1", email = "petugas@ternakku.id")
        val manager = SessionManager(store)
        manager.logout()

        assertNull(store.token)
        assertNull(manager.token)
        assertEquals(SessionState.Unauthenticated(SessionEndReason.LOGGED_OUT), manager.state.value)
    }

    @Test
    fun `expiry clears session and reports expired`() {
        val store = FakeSessionStore(token = "token-1", email = "petugas@ternakku.id")
        val manager = SessionManager(store)
        manager.expire()

        assertNull(store.token)
        assertEquals(SessionState.Unauthenticated(SessionEndReason.EXPIRED), manager.state.value)
    }
}

private class FakeSessionStore(
    var token: String? = null,
    var email: String = "",
) : SessionStore {
    override fun readToken(): String? = token
    override fun readEmail(): String = email
    override fun save(session: LoginSession) {
        token = session.token
        email = session.email
    }

    override fun clear() {
        token = null
        email = ""
    }
}
