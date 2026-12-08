package com.nusadataindonesia.ucp2_pam.ui.register

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nusadataindonesia.ucp2_pam.R
import com.nusadataindonesia.ucp2_pam.data.model.RegisterField
import com.nusadataindonesia.ucp2_pam.domain.ConfirmationError
import com.nusadataindonesia.ucp2_pam.domain.EmailError
import com.nusadataindonesia.ucp2_pam.domain.PasswordError
import com.nusadataindonesia.ucp2_pam.domain.UsernameError
import com.nusadataindonesia.ucp2_pam.ui.components.AppTextField
import com.nusadataindonesia.ucp2_pam.ui.components.AppTopBar
import com.nusadataindonesia.ucp2_pam.ui.components.ErrorBanner
import com.nusadataindonesia.ucp2_pam.ui.components.PasswordField
import com.nusadataindonesia.ucp2_pam.ui.components.PrimaryButton
import com.nusadataindonesia.ucp2_pam.ui.theme.AppSizes
import com.nusadataindonesia.ucp2_pam.ui.theme.AppSpacing

@Composable
fun RegisterRoute(
    viewModel: RegisterViewModel,
    onBack: () -> Unit,
    onRegistered: (String) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is RegisterEvent.Registered -> onRegistered(event.email)
            }
        }
    }
    RegisterScreen(
        state = state,
        onBack = onBack,
        onUsernameChange = viewModel::onUsernameChange,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onConfirmationChange = viewModel::onConfirmationChange,
        onTogglePassword = viewModel::togglePasswordVisibility,
        onToggleConfirmation = viewModel::toggleConfirmationVisibility,
        onSubmit = viewModel::submit,
    )
}

@Composable
fun RegisterScreen(
    state: RegisterUiState,
    onBack: () -> Unit,
    onUsernameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmationChange: (String) -> Unit,
    onTogglePassword: () -> Unit,
    onToggleConfirmation: () -> Unit,
    onSubmit: () -> Unit,
) {
    val bannerText = when (state.banner) {
        RegisterBanner.VALIDATION -> stringResource(R.string.register_error_validation)
        RegisterBanner.DUPLICATE -> stringResource(R.string.register_error_duplicate)
        RegisterBanner.CONNECTION -> stringResource(R.string.register_error_connection)
        RegisterBanner.UNAVAILABLE -> stringResource(R.string.register_error_unavailable)
        RegisterBanner.SERVER -> stringResource(R.string.register_error_server)
        null -> null
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = stringResource(R.string.register_title),
                onBack = onBack,
                backContentDescription = stringResource(R.string.register_back_description),
            )
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AppSpacing.pageMargin, vertical = AppSpacing.grid4),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier.widthIn(max = AppSizes.contentMaxWidth),
                verticalArrangement = Arrangement.Top,
            ) {
                Text(
                    text = stringResource(R.string.register_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                if (bannerText != null) {
                    Spacer(Modifier.height(AppSpacing.grid4))
                    ErrorBanner(
                        message = bannerText,
                        emphasized = state.banner == RegisterBanner.DUPLICATE,
                    )
                }

                Spacer(Modifier.height(AppSpacing.grid6))

                AppTextField(
                    value = state.username,
                    onValueChange = onUsernameChange,
                    label = stringResource(R.string.register_username_label),
                    placeholder = stringResource(R.string.register_username_placeholder),
                    errorText = usernameErrorText(state),
                    enabled = !state.isSubmitting,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next,
                    ),
                )
                Spacer(Modifier.height(AppSpacing.grid4))
                AppTextField(
                    value = state.email,
                    onValueChange = onEmailChange,
                    label = stringResource(R.string.register_email_label),
                    placeholder = stringResource(R.string.register_email_placeholder),
                    errorText = emailErrorText(state),
                    enabled = !state.isSubmitting,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                    ),
                )
                Spacer(Modifier.height(AppSpacing.grid4))
                PasswordField(
                    value = state.password,
                    onValueChange = onPasswordChange,
                    label = stringResource(R.string.register_password_label),
                    placeholder = stringResource(R.string.register_password_placeholder),
                    visible = state.passwordVisible,
                    onToggleVisibility = onTogglePassword,
                    errorText = passwordErrorText(state),
                    enabled = !state.isSubmitting,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Next,
                    ),
                    showContentDescription = stringResource(R.string.register_show_password),
                    hideContentDescription = stringResource(R.string.register_hide_password),
                )
                Spacer(Modifier.height(AppSpacing.grid4))
                PasswordField(
                    value = state.confirmation,
                    onValueChange = onConfirmationChange,
                    label = stringResource(R.string.register_confirmation_label),
                    placeholder = stringResource(R.string.register_confirmation_placeholder),
                    visible = state.confirmationVisible,
                    onToggleVisibility = onToggleConfirmation,
                    errorText = confirmationErrorText(state),
                    enabled = !state.isSubmitting,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (!state.isSubmitting) onSubmit()
                        },
                    ),
                    showContentDescription = stringResource(R.string.register_show_confirmation),
                    hideContentDescription = stringResource(R.string.register_hide_confirmation),
                )
                Spacer(Modifier.height(AppSpacing.grid6))
                PrimaryButton(
                    text = stringResource(R.string.register_submit),
                    onClick = onSubmit,
                    enabled = !state.isSubmitting,
                    loading = state.isSubmitting,
                    loadingText = stringResource(R.string.register_processing),
                )
                Spacer(Modifier.height(AppSpacing.grid6))
            }
        }
    }
}

@Composable
private fun usernameErrorText(state: RegisterUiState): String? = when {
    state.usernameError == UsernameError.EMPTY ->
        stringResource(R.string.register_error_username_empty)
    state.usernameError == UsernameError.TOO_SHORT ->
        stringResource(R.string.register_error_username_too_short)
    state.usernameError == UsernameError.TOO_LONG ->
        stringResource(R.string.register_error_username_too_long)
    state.usernameError == UsernameError.CONTAINS_WHITESPACE ->
        stringResource(R.string.register_error_username_whitespace)
    RegisterField.USERNAME in state.serverFieldErrors ->
        stringResource(R.string.register_error_username_server)
    else -> null
}

@Composable
private fun emailErrorText(state: RegisterUiState): String? = when {
    state.emailError == EmailError.EMPTY -> stringResource(R.string.register_error_email_empty)
    state.emailError == EmailError.TOO_LONG ->
        stringResource(R.string.register_error_email_too_long)
    state.emailError == EmailError.INVALID -> stringResource(R.string.register_error_email_invalid)
    RegisterField.EMAIL in state.serverFieldErrors ->
        stringResource(R.string.register_error_email_server)
    else -> null
}

@Composable
private fun passwordErrorText(state: RegisterUiState): String? = when {
    state.passwordError == PasswordError.EMPTY ->
        stringResource(R.string.register_error_password_empty)
    state.passwordError == PasswordError.TOO_SHORT ->
        stringResource(R.string.register_error_password_too_short)
    state.passwordError == PasswordError.TOO_LONG ->
        stringResource(R.string.register_error_password_too_long)
    RegisterField.PASSWORD in state.serverFieldErrors ->
        stringResource(R.string.register_error_password_server)
    else -> null
}

@Composable
private fun confirmationErrorText(state: RegisterUiState): String? = when {
    state.confirmationError == ConfirmationError.EMPTY ->
        stringResource(R.string.register_error_confirmation_empty)
    state.confirmationError == ConfirmationError.MISMATCH ->
        stringResource(R.string.register_error_confirmation_mismatch)
    RegisterField.CONFIRMATION in state.serverFieldErrors ->
        stringResource(R.string.register_error_confirmation_server)
    else -> null
}
