package com.nusadataindonesia.ucp2_pam.data

import com.nusadataindonesia.ucp2_pam.data.model.LoginSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface SessionState {
    data class Authenticated(val session: LoginSession) : SessionState

    data class Unauthenticated(val reason: SessionEndReason) : SessionState
}

enum class SessionEndReason {
    NONE,
    LOGGED_OUT,
    EXPIRED,
}

class SessionManager(private val store: SessionStore) {
    private val initial: SessionState = store.readToken()?.let { token ->
        SessionState.Authenticated(LoginSession(token = token, email = store.readEmail()))
    } ?: SessionState.Unauthenticated(SessionEndReason.NONE)

    private val _state = MutableStateFlow(initial)
    val state: StateFlow<SessionState> = _state.asStateFlow()

    val token: String?
        get() = (_state.value as? SessionState.Authenticated)?.session?.token

    fun onLoggedIn(session: LoginSession) {
        store.save(session)
        _state.value = SessionState.Authenticated(session)
    }

    fun logout() {
        store.clear()
        _state.value = SessionState.Unauthenticated(SessionEndReason.LOGGED_OUT)
    }

    fun expire() {
        store.clear()
        _state.value = SessionState.Unauthenticated(SessionEndReason.EXPIRED)
    }
}
