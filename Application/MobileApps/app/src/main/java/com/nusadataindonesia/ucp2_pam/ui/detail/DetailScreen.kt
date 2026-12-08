package com.nusadataindonesia.ucp2_pam.ui.detail

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nusadataindonesia.ucp2_pam.R
import com.nusadataindonesia.ucp2_pam.data.model.Hewan
import com.nusadataindonesia.ucp2_pam.domain.TernakFormatters
import com.nusadataindonesia.ucp2_pam.ui.components.AppTopBar
import com.nusadataindonesia.ucp2_pam.ui.components.ConfirmDialog
import com.nusadataindonesia.ucp2_pam.ui.components.DestructiveOutlinedButton
import com.nusadataindonesia.ucp2_pam.ui.components.EmptyState
import com.nusadataindonesia.ucp2_pam.ui.components.LoadingStatus
import com.nusadataindonesia.ucp2_pam.ui.components.PrimaryButton
import com.nusadataindonesia.ucp2_pam.ui.components.StatusChip
import com.nusadataindonesia.ucp2_pam.ui.theme.AppRadius
import com.nusadataindonesia.ucp2_pam.ui.theme.AppSizes
import com.nusadataindonesia.ucp2_pam.ui.theme.AppSpacing

@Composable
fun DetailRoute(
    viewModel: DetailViewModel,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDeleted: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.onScreenShown() }
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            if (event == DetailEvent.Deleted) onDeleted()
        }
    }
    DetailScreen(
        state = state,
        onBack = onBack,
        onEdit = onEdit,
        onRetry = viewModel::retry,
        onRequestDelete = viewModel::requestDelete,
        onCancelDelete = viewModel::cancelDelete,
        onConfirmDelete = viewModel::confirmDelete,
    )
}

@Composable
fun DetailScreen(
    state: DetailUiState,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onRetry: () -> Unit,
    onRequestDelete: () -> Unit,
    onCancelDelete: () -> Unit,
    onConfirmDelete: () -> Unit,
) {
    BackHandler(enabled = state.showDeleteDialog, onBack = onCancelDelete)

    Scaffold(
        topBar = {
            AppTopBar(
                title = stringResource(R.string.detail_title),
                onBack = onBack,
                backContentDescription = stringResource(R.string.detail_back_description),
            )
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when {
                state.isLoading -> LoadingDetail()
                state.isNotFound -> NotFoundDetail(onBack = onBack)
                state.loadFailed -> ErrorDetail(onRetry = onRetry)
                state.hewan != null -> DetailContent(
                    hewan = state.hewan,
                    onEdit = onEdit,
                    onDelete = onRequestDelete,
                )
            }
        }
    }

    val hewan = state.hewan
    if (state.showDeleteDialog && hewan != null) {
        ConfirmDialog(
            title = stringResource(R.string.delete_dialog_title, hewan.nama),
            body = stringResource(R.string.delete_dialog_body),
            confirmLabel = stringResource(R.string.action_delete),
            cancelLabel = stringResource(R.string.action_cancel),
            onConfirm = onConfirmDelete,
            onDismiss = onCancelDelete,
            destructive = true,
            busy = state.isDeleting,
            busyLabel = stringResource(R.string.delete_in_progress),
            errorText = if (state.deleteFailed) {
                stringResource(R.string.delete_failed)
            } else {
                null
            },
        )
    }
}

@Composable
private fun LoadingDetail() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .padding(AppSpacing.pageMargin),
        contentAlignment = Alignment.Center,
    ) {
        LoadingStatus(
            text = stringResource(R.string.detail_loading),
            modifier = Modifier.widthIn(max = 260.dp),
        )
    }
}

@Composable
private fun NotFoundDetail(onBack: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        EmptyState(
            iconRes = R.drawable.ic_find_in_page,
            title = stringResource(R.string.detail_not_found_title),
            body = stringResource(R.string.detail_not_found_body),
            iconBackground = MaterialTheme.colorScheme.errorContainer,
            iconTint = MaterialTheme.colorScheme.onErrorContainer,
            action = {
                PrimaryButton(
                    text = stringResource(R.string.detail_back_to_catalog),
                    onClick = onBack,
                    modifier = Modifier.widthIn(max = 260.dp),
                )
            },
        )
    }
}

@Composable
private fun ErrorDetail(onRetry: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        EmptyState(
            iconRes = R.drawable.ic_cloud_off,
            title = stringResource(R.string.detail_error_title),
            body = stringResource(R.string.detail_error_body),
            iconBackground = MaterialTheme.colorScheme.errorContainer,
            iconTint = MaterialTheme.colorScheme.onErrorContainer,
            action = {
                PrimaryButton(
                    text = stringResource(R.string.action_retry),
                    onClick = onRetry,
                    leadingIcon = painterResource(R.drawable.ic_refresh),
                    modifier = Modifier.widthIn(max = 240.dp),
                )
            },
        )
    }
}

@Composable
private fun DetailContent(hewan: Hewan, onEdit: () -> Unit, onDelete: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(
                start = AppSpacing.pageMargin,
                end = AppSpacing.pageMargin,
                top = AppSpacing.grid4,
                bottom = AppSpacing.grid6,
            ),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.grid6),
    ) {
        DetailCard(hewan = hewan)
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.grid3)) {
            PrimaryButton(
                text = stringResource(R.string.detail_edit),
                onClick = onEdit,
                leadingIcon = painterResource(R.drawable.ic_edit),
            )
            DestructiveOutlinedButton(
                text = stringResource(R.string.detail_delete),
                onClick = onDelete,
                leadingIcon = painterResource(R.drawable.ic_delete),
            )
        }
    }
}

@Composable
private fun DetailCard(hewan: Hewan) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(AppRadius.medium),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(AppSpacing.pageMargin)) {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val fontScale = LocalDensity.current.fontScale
                val stacked = maxWidth < 300.dp || fontScale > 1.2f
                val identity = @Composable {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(AppRadius.small),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ) {
                            Box(
                                modifier = Modifier.size(AppSizes.detailIcon),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_pets),
                                    contentDescription = null,
                                    modifier = Modifier.size(AppSizes.iconLarge),
                                )
                            }
                        }
                        Spacer(Modifier.width(AppSpacing.grid3))
                        Column {
                            Text(
                                text = hewan.nama,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                            )
                            Text(
                                text = hewan.jenis,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                if (stacked) {
                    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.grid3)) {
                        identity()
                        StatusChip(status = hewan.status)
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            identity()
                        }
                        Spacer(Modifier.width(AppSpacing.grid3))
                        StatusChip(status = hewan.status)
                    }
                }
            }
            Spacer(Modifier.height(AppSpacing.grid4))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(AppSpacing.grid4))
            DetailField(
                label = stringResource(R.string.detail_price_label),
                value = TernakFormatters.formatRupiah(
                    hewan.harga,
                    stringResource(R.string.currency_prefix),
                ),
                valueStyle = MaterialTheme.typography.titleLarge,
                showDivider = true,
            )
            DetailField(
                label = stringResource(R.string.detail_type_label),
                value = hewan.jenis,
                showDivider = true,
            )
            DetailField(
                label = stringResource(R.string.detail_birth_date_label),
                value = TernakFormatters.formatTanggal(
                    hewan.tanggalLahir,
                    stringResource(R.string.detail_not_recorded),
                ),
                showDivider = false,
            )
        }
    }
}

@Composable
private fun DetailField(
    label: String,
    value: String,
    valueStyle: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.bodyLarge,
    showDivider: Boolean,
) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(Modifier.height(AppSpacing.grid1))
    Text(
        text = value,
        style = valueStyle,
        color = MaterialTheme.colorScheme.onSurface,
    )
    if (showDivider) {
        Spacer(Modifier.height(AppSpacing.grid3))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Spacer(Modifier.height(AppSpacing.grid4))
    }
}
