package com.nusadataindonesia.ucp2_pam.ui.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.nusadataindonesia.ucp2_pam.AppContainer
import com.nusadataindonesia.ucp2_pam.data.HewanRepository
import com.nusadataindonesia.ucp2_pam.data.SessionManager
import com.nusadataindonesia.ucp2_pam.data.model.DataResult
import com.nusadataindonesia.ucp2_pam.data.model.FailureKind
import com.nusadataindonesia.ucp2_pam.data.sessionKey
import com.nusadataindonesia.ucp2_pam.domain.SearchFilter
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

data class CatalogUiState(
    val isLoading: Boolean = true,
    val items: List<com.nusadataindonesia.ucp2_pam.data.model.Hewan> = emptyList(),
    val query: String = "",
    val loadFailed: Boolean = false,
    val hasLoadedOnce: Boolean = false,
    val showLogoutDialog: Boolean = false,
) {
    val filteredItems: List<com.nusadataindonesia.ucp2_pam.data.model.Hewan>
        get() = SearchFilter.filter(items, query)

    val hasSearch: Boolean
        get() = query.isNotBlank()
}

class CatalogViewModel(
    private val repository: HewanRepository,
    private val sessionManager: SessionManager,
) : ViewModel() {

    private val _state = MutableStateFlow(CatalogUiState())
    val state: StateFlow<CatalogUiState> = _state.asStateFlow()

    private var loadJob: Job? = null

    init {
        observeSession()
    }

    private fun observeSession() {
        var currentKey = sessionManager.state.value.sessionKey()
        viewModelScope.launch {
            sessionManager.state
                .map { it.sessionKey() }
                .distinctUntilChanged()
                .collect { key ->
                    if (key == currentKey) return@collect
                    currentKey = key
                    resetForSession()
                }
        }
    }

    private fun resetForSession() {
        loadJob?.cancel()
        val authenticated = sessionManager.token != null
        _state.value = CatalogUiState(isLoading = authenticated)
        if (authenticated) load(showLoading = true)
    }

    fun onScreenShown() {
        when {
            !_state.value.hasLoadedOnce -> load(showLoading = true)
            !_state.value.loadFailed -> load(showLoading = false)
        }
    }

    fun retry() = load(showLoading = true)

    fun onQueryChange(value: String) {
        _state.value = _state.value.copy(query = value)
    }

    fun clearSearch() {
        _state.value = _state.value.copy(query = "")
    }

    fun requestLogout() {
        _state.value = _state.value.copy(showLogoutDialog = true)
    }

    fun cancelLogout() {
        _state.value = _state.value.copy(showLogoutDialog = false)
    }

    fun confirmLogout() {
        _state.value = _state.value.copy(showLogoutDialog = false)
        sessionManager.logout()
    }

    private fun load(showLoading: Boolean) {
        if (loadJob?.isActive == true) return
        val current = _state.value
        if (showLoading) {
            _state.value = current.copy(isLoading = true, loadFailed = false)
        }
        loadJob = viewModelScope.launch {
            when (val result = repository.getDaftar()) {
                is DataResult.Success -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        items = result.data,
                        loadFailed = false,
                        hasLoadedOnce = true,
                    )
                }

                is DataResult.Failure -> {
                    val showFailure = showLoading || current.items.isEmpty()
                    _state.value = _state.value.copy(
                        isLoading = false,
                        loadFailed = showFailure && result.kind != FailureKind.UNAUTHORIZED,
                        hasLoadedOnce = true,
                    )
                }
            }
        }
    }

    companion object {
        fun factory(container: AppContainer) = viewModelFactory {
            initializer {
                CatalogViewModel(container.repository, container.sessionManager)
            }
        }
    }
}
