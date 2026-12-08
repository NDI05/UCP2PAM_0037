package com.nusadataindonesia.ucp2_pam.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.nusadataindonesia.ucp2_pam.AppContainer
import com.nusadataindonesia.ucp2_pam.data.HewanRepository
import com.nusadataindonesia.ucp2_pam.data.SessionManager
import com.nusadataindonesia.ucp2_pam.data.model.DataResult
import com.nusadataindonesia.ucp2_pam.data.model.FailureKind
import com.nusadataindonesia.ucp2_pam.domain.LoginValidator
import com.nusadataindonesia.ucp2_pam.domain.RegisterValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class LoginBanner {
    INVALID_CREDENTIALS,
    CONNECTION,
    UNAVAILABLE,
}

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val emailError: Boolean = false,
    val passwordError: Boolean = false,
    val banner: LoginBanner? = null,
    val registrationSucceeded: Boolean = false,
    val isSubmitting: Boolean = false,
)

class LoginViewModel(
    private val repository: HewanRepository,
    private val sessionManager: SessionManager,
) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    fun onEmailChange(value: String) {
        _state.value = _state.value.copy(
            email = value,
            emailError = false,
            banner = null,
            registrationSucceeded = false,
        )
    }

    fun onPasswordChange(value: String) {
        _state.value = _state.value.copy(
            password = value,
            passwordError = false,
            banner = null,
            registrationSucceeded = false,
        )
    }

    fun onRegistrationSucceeded(email: String) {
        _state.value = _state.value.copy(
            email = RegisterValidator.normalizeEmail(email),
            password = "",
            passwordVisible = false,
            emailError = false,
            passwordError = false,
            banner = null,
            registrationSucceeded = true,
            isSubmitting = false,
        )
    }

    fun togglePasswordVisibility() {
        _state.value = _state.value.copy(passwordVisible = !_state.value.passwordVisible)
    }

    fun submit() {
        val current = _state.value
        if (current.isSubmitting) return
        val emailInvalid = !LoginValidator.isEmailValid(current.email)
        val passwordInvalid = !LoginValidator.isPasswordValid(current.password)
        if (emailInvalid || passwordInvalid) {
            _state.value = current.copy(
                emailError = emailInvalid,
                passwordError = passwordInvalid,
                banner = null,
                registrationSucceeded = false,
            )
            return
        }
        _state.value = current.copy(
            isSubmitting = true,
            emailError = false,
            passwordError = false,
            banner = null,
            registrationSucceeded = false,
        )
        viewModelScope.launch {
            when (val result = repository.login(current.email, current.password)) {
                is DataResult.Success -> {
                    sessionManager.onLoggedIn(result.data)
                }

                is DataResult.Failure -> {
                    _state.value = _state.value.copy(
                        isSubmitting = false,
                        banner = when (result.kind) {
                            FailureKind.INVALID_CREDENTIALS -> LoginBanner.INVALID_CREDENTIALS
                            FailureKind.UNAVAILABLE -> LoginBanner.UNAVAILABLE
                            else -> LoginBanner.CONNECTION
                        },
                    )
                }
            }
        }
    }

    companion object {
        fun factory(container: AppContainer) = viewModelFactory {
            initializer {
                LoginViewModel(container.repository, container.sessionManager)
            }
        }
    }
}
