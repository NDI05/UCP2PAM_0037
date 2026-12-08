package com.nusadataindonesia.ucp2_pam.data

import com.nusadataindonesia.ucp2_pam.data.model.LoginSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class SessionKeyTest {

    @Test
    fun `different accounts never share a nav host key`() {
        val accountA = SessionState.Authenticated(
            LoginSession(token = "token-a", email = "a@example.invalid"),
        )
        val accountB = SessionState.Authenticated(
            LoginSession(token = "token-b", email = "b@example.invalid"),
        )

        assertNotEquals(accountA.sessionKey(), accountB.sessionKey())
    }

    @Test
    fun `same account email with a new token is a new session`() {
        val firstLogin = SessionState.Authenticated(
            LoginSession(token = "token-1", email = "petugas@example.invalid"),
        )
        val secondLogin = SessionState.Authenticated(
            LoginSession(token = "token-2", email = "petugas@example.invalid"),
        )

        assertNotEquals(firstLogin.sessionKey(), secondLogin.sessionKey())
    }

    @Test
    fun `guest reasons keep the login screen scoped`() {
        val loggedOut = SessionState.Unauthenticated(SessionEndReason.LOGGED_OUT)
        val expired = SessionState.Unauthenticated(SessionEndReason.EXPIRED)

        assertEquals(SessionKey.Guest(SessionEndReason.LOGGED_OUT), loggedOut.sessionKey())
        assertNotEquals(loggedOut.sessionKey(), expired.sessionKey())
    }
}
