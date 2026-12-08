package com.nusadataindonesia.ucp2_pam.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nusadataindonesia.ucp2_pam.R
import com.nusadataindonesia.ucp2_pam.TernakKuApp
import com.nusadataindonesia.ucp2_pam.data.SessionEndReason
import com.nusadataindonesia.ucp2_pam.data.SessionState
import com.nusadataindonesia.ucp2_pam.data.sessionKey
import com.nusadataindonesia.ucp2_pam.ui.navigation.TernakKuNavHost
import com.nusadataindonesia.ucp2_pam.ui.theme.AppRadius
import com.nusadataindonesia.ucp2_pam.ui.theme.AppSizes
import com.nusadataindonesia.ucp2_pam.ui.theme.AppSpacing

@Composable
fun AppRoot() {
    val context = LocalContext.current
    val resources = LocalResources.current
    val container = (context.applicationContext as TernakKuApp).container
    val appViewModel: AppViewModel = viewModel(factory = AppViewModel.factory(container))
    val session by appViewModel.session.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(container) {
        container.snackbarController.messages.collect { message ->
            snackbarHostState.showSnackbar(
                message = resources.getString(message.textRes),
                duration = SnackbarDuration.Short,
            )
        }
    }

    val authenticated = session is SessionState.Authenticated
    val sessionEndReason = (session as? SessionState.Unauthenticated)?.reason
        ?: SessionEndReason.NONE
    val sessionKey = session.sessionKey()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        key(sessionKey) {
            TernakKuNavHost(
                authenticated = authenticated,
                sessionEndReason = sessionEndReason,
                container = container,
            )
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = AppSpacing.pageMargin, vertical = AppSpacing.grid4),
        ) { data ->
            Snackbar(
                shape = RoundedCornerShape(AppRadius.medium),
                containerColor = MaterialTheme.colorScheme.inverseSurface,
                contentColor = MaterialTheme.colorScheme.inverseOnSurface,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(R.drawable.ic_check_circle),
                        contentDescription = null,
                        modifier = Modifier.size(AppSizes.icon),
                        tint = MaterialTheme.colorScheme.primaryContainer,
                    )
                    Spacer(Modifier.width(AppSpacing.grid2))
                    Text(
                        text = data.visuals.message,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
    }
}
