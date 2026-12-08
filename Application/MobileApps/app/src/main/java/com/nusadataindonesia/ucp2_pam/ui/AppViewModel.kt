package com.nusadataindonesia.ucp2_pam.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.nusadataindonesia.ucp2_pam.AppContainer
import com.nusadataindonesia.ucp2_pam.data.SessionManager
import com.nusadataindonesia.ucp2_pam.data.SessionState
import kotlinx.coroutines.flow.StateFlow

class AppViewModel(private val sessionManager: SessionManager) : ViewModel() {
    val session: StateFlow<SessionState> = sessionManager.state

    fun logout() = sessionManager.logout()

    companion object {
        fun factory(container: AppContainer) = viewModelFactory {
            initializer { AppViewModel(container.sessionManager) }
        }
    }
}
