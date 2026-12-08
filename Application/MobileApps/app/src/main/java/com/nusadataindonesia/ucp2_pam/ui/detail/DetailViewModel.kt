package com.nusadataindonesia.ucp2_pam.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.nusadataindonesia.ucp2_pam.AppContainer
import com.nusadataindonesia.ucp2_pam.R
import com.nusadataindonesia.ucp2_pam.core.SnackbarController
import com.nusadataindonesia.ucp2_pam.data.HewanRepository
import com.nusadataindonesia.ucp2_pam.data.SessionManager
import com.nusadataindonesia.ucp2_pam.data.model.DataResult
import com.nusadataindonesia.ucp2_pam.data.model.FailureKind
import com.nusadataindonesia.ucp2_pam.data.model.Hewan
import com.nusadataindonesia.ucp2_pam.data.sessionKey
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

data class DetailUiState(
    val isLoading: Boolean = true,
    val hewan: Hewan? = null,
    val isNotFound: Boolean = false,
    val loadFailed: Boolean = false,
    val hasLoadedOnce: Boolean = false,
    val showDeleteDialog: Boolean = false,
    val isDeleting: Boolean = false,
    val deleteFailed: Boolean = false,
)

sealed interface DetailEvent {
    data object Deleted : DetailEvent
}

class DetailViewModel(
    private val repository: HewanRepository,
    private val snackbarController: SnackbarController,
    private val sessionManager: SessionManager,
    private val hewanId: String,
) : ViewModel() {

    private val _state = MutableStateFlow(DetailUiState())
    val state: StateFlow<DetailUiState> = _state.asStateFlow()

    private val eventChannel = Channel<DetailEvent>(Channel.BUFFERED)
    val events: Flow<DetailEvent> = eventChannel.receiveAsFlow()

    private var loadJob: Job? = null
    private var deleteJob: Job? = null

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
        deleteJob?.cancel()
        val authenticated = sessionManager.token != null
        _state.value = DetailUiState(isLoading = authenticated)
        if (authenticated) load(showLoading = true)
    }

    fun onScreenShown() {
        when {
            !_state.value.hasLoadedOnce -> load(showLoading = true)
            !_state.value.isNotFound && !_state.value.loadFailed -> load(showLoading = false)
        }
    }

    fun retry() = load(showLoading = true)

    fun requestDelete() {
        if (_state.value.isDeleting) return
        _state.value = _state.value.copy(showDeleteDialog = true, deleteFailed = false)
    }

    fun cancelDelete() {
        if (_state.value.isDeleting) return
        _state.value = _state.value.copy(showDeleteDialog = false, deleteFailed = false)
    }

    fun confirmDelete() {
        if (deleteJob?.isActive == true || _state.value.hewan == null) return
        _state.value = _state.value.copy(isDeleting = true, deleteFailed = false)
        deleteJob = viewModelScope.launch {
            when (repository.hapus(hewanId)) {
                is DataResult.Success -> {
                    _state.value = _state.value.copy(
                        isDeleting = false,
                        showDeleteDialog = false,
                    )
                    snackbarController.show(R.string.snackbar_deleted)
                    eventChannel.send(DetailEvent.Deleted)
                }

                is DataResult.Failure -> {
                    _state.value = _state.value.copy(
                        isDeleting = false,
                        deleteFailed = true,
                    )
                }
            }
        }
    }

    private fun load(showLoading: Boolean) {
        if (loadJob?.isActive == true) return
        if (showLoading) {
            _state.value = _state.value.copy(
                isLoading = true,
                loadFailed = false,
                isNotFound = false,
            )
        }
        loadJob = viewModelScope.launch {
            when (val result = repository.getDetail(hewanId)) {
                is DataResult.Success -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        hewan = result.data,
                        isNotFound = false,
                        loadFailed = false,
                        hasLoadedOnce = true,
                    )
                }

                is DataResult.Failure -> {
                    when (result.kind) {
                        FailureKind.NOT_FOUND -> _state.value = _state.value.copy(
                            isLoading = false,
                            hewan = null,
                            isNotFound = true,
                            loadFailed = false,
                            hasLoadedOnce = true,
                        )

                        FailureKind.UNAUTHORIZED -> _state.value = _state.value.copy(
                            isLoading = false,
                            hasLoadedOnce = true,
                        )

                        else -> {
                            if (_state.value.hewan == null) {
                                _state.value = _state.value.copy(
                                    isLoading = false,
                                    loadFailed = true,
                                    hasLoadedOnce = true,
                                )
                            } else {
                                _state.value = _state.value.copy(
                                    isLoading = false,
                                    hasLoadedOnce = true,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    companion object {
        fun factory(container: AppContainer, hewanId: String) = viewModelFactory {
            initializer {
                DetailViewModel(
                    repository = container.repository,
                    snackbarController = container.snackbarController,
                    sessionManager = container.sessionManager,
                    hewanId = hewanId,
                )
            }
        }
    }
}
