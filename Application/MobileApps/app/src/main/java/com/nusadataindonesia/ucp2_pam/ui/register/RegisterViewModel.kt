package com.nusadataindonesia.ucp2_pam.ui.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.nusadataindonesia.ucp2_pam.AppContainer
import com.nusadataindonesia.ucp2_pam.data.HewanRepository
import com.nusadataindonesia.ucp2_pam.data.model.DataResult
import com.nusadataindonesia.ucp2_pam.data.model.FailureKind
import com.nusadataindonesia.ucp2_pam.data.model.RegisterField
import com.nusadataindonesia.ucp2_pam.domain.ConfirmationError
import com.nusadataindonesia.ucp2_pam.domain.EmailError
import com.nusadataindonesia.ucp2_pam.domain.PasswordError
import com.nusadataindonesia.ucp2_pam.domain.RegisterValidator
import com.nusadataindonesia.ucp2_pam.domain.UsernameError
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

enum class RegisterBanner {
    VALIDATION,
    DUPLICATE,
    CONNECTION,
    UNAVAILABLE,
    SERVER,
}

data class RegisterUiState(
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val confirmation: String = "",
    val passwordVisible: Boolean = false,
    val confirmationVisible: Boolean = false,
    val usernameError: UsernameError? = null,
    val emailError: EmailError? = null,
    val passwordError: PasswordError? = null,
    val confirmationError: ConfirmationError? = null,
    val serverFieldErrors: Set<RegisterField> = emptySet(),
    val banner: RegisterBanner? = null,
    val isSubmitting: Boolean = false,
)

sealed interface RegisterEvent {
    data class Registered(val email: String) : RegisterEvent
}

class RegisterViewModel(
    private val repository: HewanRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(RegisterUiState())
    val state: StateFlow<RegisterUiState> = _state.asStateFlow()

    private val eventChannel = Channel<RegisterEvent>(Channel.BUFFERED)
    val events: Flow<RegisterEvent> = eventChannel.receiveAsFlow()

    fun onUsernameChange(value: String) {
        _state.value = _state.value.copy(
            username = value,
            usernameError = null,
            serverFieldErrors = _state.value.serverFieldErrors - RegisterField.USERNAME,
            banner = null,
        )
    }

    fun onEmailChange(value: String) {
        _state.value = _state.value.copy(
            email = value,
            emailError = null,
            serverFieldErrors = _state.value.serverFieldErrors - RegisterField.EMAIL,
            banner = null,
        )
    }

    fun onPasswordChange(value: String) {
        _state.value = _state.value.copy(
            password = value,
            passwordError = null,
            confirmationError = null,
            serverFieldErrors = _state.value.serverFieldErrors -
                RegisterField.PASSWORD - RegisterField.CONFIRMATION,
            banner = null,
        )
    }

    fun onConfirmationChange(value: String) {
        _state.value = _state.value.copy(
            confirmation = value,
            confirmationError = null,
            serverFieldErrors = _state.value.serverFieldErrors - RegisterField.CONFIRMATION,
            banner = null,
        )
    }

    fun togglePasswordVisibility() {
        _state.value = _state.value.copy(passwordVisible = !_state.value.passwordVisible)
    }

    fun toggleConfirmationVisibility() {
        _state.value = _state.value.copy(
            confirmationVisible = !_state.value.confirmationVisible,
        )
    }

    fun submit() {
        val current = _state.value
        if (current.isSubmitting) return

        val validation = RegisterValidator.validate(
            username = current.username,
            email = current.email,
            password = current.password,
            confirmation = current.confirmation,
        )
        if (!validation.isValid) {
            _state.value = current.copy(
                usernameError = validation.usernameError,
                emailError = validation.emailError,
                passwordError = validation.passwordError,
                confirmationError = validation.confirmationError,
                serverFieldErrors = emptySet(),
                banner = null,
            )
            return
        }

        _state.value = current.copy(
            usernameError = null,
            emailError = null,
            passwordError = null,
            confirmationError = null,
            serverFieldErrors = emptySet(),
            banner = null,
            isSubmitting = true,
        )
        viewModelScope.launch {
            when (
                val result = repository.register(
                    username = current.username,
                    email = current.email,
                    password = current.password,
                )
            ) {
                is DataResult.Success -> {
                    _state.value = _state.value.copy(
                        password = "",
                        confirmation = "",
                        isSubmitting = false,
                    )
                    eventChannel.send(RegisterEvent.Registered(result.data.email))
                }

                is DataResult.Failure -> {
                    val serverFields = result.fieldErrors.keys
                    _state.value = _state.value.copy(
                        isSubmitting = false,
                        serverFieldErrors = serverFields,
                        banner = when (result.kind) {
                            FailureKind.VALIDATION -> {
                                if (serverFields.isEmpty()) RegisterBanner.VALIDATION else null
                            }

                            FailureKind.DUPLICATE -> RegisterBanner.DUPLICATE
                            FailureKind.NETWORK -> RegisterBanner.CONNECTION
                            FailureKind.UNAVAILABLE -> RegisterBanner.UNAVAILABLE
                            else -> RegisterBanner.SERVER
                        },
                    )
                }
            }
        }
    }

    companion object {
        fun factory(container: AppContainer) = viewModelFactory {
            initializer {
                RegisterViewModel(container.repository)
            }
        }
    }
}
