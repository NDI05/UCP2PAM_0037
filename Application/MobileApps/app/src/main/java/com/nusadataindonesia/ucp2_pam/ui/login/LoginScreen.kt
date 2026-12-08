package com.nusadataindonesia.ucp2_pam.ui.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nusadataindonesia.ucp2_pam.R
import com.nusadataindonesia.ucp2_pam.ui.components.AppTextField
import com.nusadataindonesia.ucp2_pam.ui.components.ErrorBanner
import com.nusadataindonesia.ucp2_pam.ui.components.PasswordField
import com.nusadataindonesia.ucp2_pam.ui.components.PrimaryButton
import com.nusadataindonesia.ucp2_pam.ui.components.SecondaryOutlinedButton
import com.nusadataindonesia.ucp2_pam.ui.components.SuccessBanner
import com.nusadataindonesia.ucp2_pam.ui.theme.AppRadius
import com.nusadataindonesia.ucp2_pam.ui.theme.AppSizes
import com.nusadataindonesia.ucp2_pam.ui.theme.AppSpacing

@Composable
fun LoginRoute(
    viewModel: LoginViewModel,
    sessionExpired: Boolean,
    onRegister: () -> Unit,
    registeredEmail: String?,
    onRegisteredNoticeShown: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(registeredEmail) {
        if (registeredEmail != null) {
            viewModel.onRegistrationSucceeded(registeredEmail)
            onRegisteredNoticeShown()
        }
    }
    LoginScreen(
        state = state,
        sessionExpired = sessionExpired,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onTogglePassword = viewModel::togglePasswordVisibility,
        onRegister = onRegister,
        onSubmit = viewModel::submit,
    )
}

@Composable
fun LoginScreen(
    state: LoginUiState,
    sessionExpired: Boolean,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePassword: () -> Unit,
    onRegister: () -> Unit,
    onSubmit: () -> Unit,
) {
    val showExpiredBanner = sessionExpired &&
        state.banner == null &&
        !state.registrationSucceeded
    val bannerText = when (state.banner) {
        LoginBanner.INVALID_CREDENTIALS -> stringResource(R.string.login_error_credentials)
        LoginBanner.CONNECTION -> stringResource(R.string.login_error_connection)
        LoginBanner.UNAVAILABLE -> stringResource(R.string.login_error_unavailable)
        null -> null
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = AppSizes.contentMaxWidth)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AppSpacing.pageMargin, vertical = AppSpacing.grid2),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(AppRadius.small),
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ) {
                    Box(
                        modifier = Modifier.size(AppSizes.cardIcon - AppSpacing.grid2),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_eco),
                            contentDescription = null,
                            modifier = Modifier.size(AppSizes.icon),
                        )
                    }
                }
                Spacer(Modifier.width(AppSpacing.grid2))
                Text(
                    text = stringResource(R.string.brand_name),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Spacer(Modifier.height(AppSpacing.grid6))

            Image(
                painter = painterResource(R.drawable.login_pasture_placeholder),
                contentDescription = stringResource(R.string.login_photo_description),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(AppSizes.photoHeight)
                    .clip(RoundedCornerShape(AppRadius.medium))
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                        shape = RoundedCornerShape(AppRadius.medium),
                    ),
            )

            if (showExpiredBanner) {
                Spacer(Modifier.height(AppSpacing.grid4))
                ErrorBanner(
                    message = stringResource(R.string.session_expired_banner),
                    iconRes = R.drawable.ic_lock_clock,
                    emphasized = true,
                )
            }

            Spacer(Modifier.height(AppSpacing.grid6))

            Text(
                text = stringResource(R.string.login_title),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(AppSpacing.grid1))
            Text(
                text = stringResource(R.string.login_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (state.registrationSucceeded) {
                Spacer(Modifier.height(AppSpacing.grid4))
                SuccessBanner(
                    message = stringResource(
                        R.string.login_registration_success,
                        state.email,
                    ),
                )
            } else if (bannerText != null) {
                Spacer(Modifier.height(AppSpacing.grid4))
                ErrorBanner(message = bannerText)
            }

            Spacer(Modifier.height(AppSpacing.grid6))

            AppTextField(
                value = state.email,
                onValueChange = onEmailChange,
                label = stringResource(R.string.login_email_label),
                placeholder = stringResource(R.string.login_email_placeholder),
                errorText = if (state.emailError) stringResource(R.string.login_error_email) else null,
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
                label = stringResource(R.string.login_password_label),
                placeholder = stringResource(R.string.login_password_placeholder),
                visible = state.passwordVisible,
                onToggleVisibility = onTogglePassword,
                errorText = if (state.passwordError) {
                    stringResource(R.string.login_error_password)
                } else {
                    null
                },
                enabled = !state.isSubmitting,
            )
            Spacer(Modifier.height(AppSpacing.grid2))
            PrimaryButton(
                text = stringResource(R.string.login_submit),
                onClick = onSubmit,
                enabled = !state.isSubmitting,
                loading = state.isSubmitting,
                loadingText = stringResource(R.string.login_processing),
                modifier = Modifier.padding(top = AppSpacing.grid2),
            )
            Spacer(Modifier.height(AppSpacing.grid4))
            Text(
                text = stringResource(R.string.login_register_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(AppSpacing.grid2))
            SecondaryOutlinedButton(
                text = stringResource(R.string.login_register),
                onClick = onRegister,
                enabled = !state.isSubmitting,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(AppSpacing.grid6))
        }
    }
}
