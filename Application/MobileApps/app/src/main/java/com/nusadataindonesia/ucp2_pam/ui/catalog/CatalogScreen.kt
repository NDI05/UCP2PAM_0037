package com.nusadataindonesia.ucp2_pam.ui.catalog

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nusadataindonesia.ucp2_pam.R
import com.nusadataindonesia.ucp2_pam.ui.components.AppTopBar
import com.nusadataindonesia.ucp2_pam.ui.components.CatalogCard
import com.nusadataindonesia.ucp2_pam.ui.components.CatalogSkeleton
import com.nusadataindonesia.ucp2_pam.ui.components.ConfirmDialog
import com.nusadataindonesia.ucp2_pam.ui.components.EmptyState
import com.nusadataindonesia.ucp2_pam.ui.components.LoadingStatus
import com.nusadataindonesia.ucp2_pam.ui.components.LogoutTopBarAction
import com.nusadataindonesia.ucp2_pam.ui.components.PrimaryButton
import com.nusadataindonesia.ucp2_pam.ui.components.SearchField
import com.nusadataindonesia.ucp2_pam.ui.components.SecondaryOutlinedButton
import com.nusadataindonesia.ucp2_pam.ui.theme.AppSizes
import com.nusadataindonesia.ucp2_pam.ui.theme.AppSpacing

@Composable
fun CatalogRoute(
    viewModel: CatalogViewModel,
    onAdd: () -> Unit,
    onOpenDetail: (String) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.onScreenShown() }
    CatalogScreen(
        state = state,
        onQueryChange = viewModel::onQueryChange,
        onClearSearch = viewModel::clearSearch,
        onRetry = viewModel::retry,
        onAdd = onAdd,
        onOpenDetail = onOpenDetail,
        onLogout = viewModel::requestLogout,
        onCancelLogout = viewModel::cancelLogout,
        onConfirmLogout = viewModel::confirmLogout,
    )
}

@Composable
fun CatalogScreen(
    state: CatalogUiState,
    onQueryChange: (String) -> Unit,
    onClearSearch: () -> Unit,
    onRetry: () -> Unit,
    onAdd: () -> Unit,
    onOpenDetail: (String) -> Unit,
    onLogout: () -> Unit,
    onCancelLogout: () -> Unit,
    onConfirmLogout: () -> Unit,
) {
    BackHandler(enabled = state.showLogoutDialog, onBack = onCancelLogout)

    Scaffold(
        topBar = {
            AppTopBar(
                title = stringResource(R.string.catalog_title),
                actions = {
                    LogoutTopBarAction(
                        text = stringResource(R.string.catalog_logout),
                        onClick = onLogout,
                    )
                },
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
                state.isLoading -> LoadingContent()
                state.loadFailed -> ErrorContent(onRetry = onRetry)
                state.items.isEmpty() -> EmptyCatalogContent(onAdd = onAdd)
                state.hasSearch && state.filteredItems.isEmpty() -> NoResultsContent(
                    query = state.query,
                    onQueryChange = onQueryChange,
                    onClearSearch = onClearSearch,
                )

                else -> CatalogListContent(
                    state = state,
                    onQueryChange = onQueryChange,
                    onClearSearch = onClearSearch,
                    onAdd = onAdd,
                    onOpenDetail = onOpenDetail,
                )
            }
        }
    }

    if (state.showLogoutDialog) {
        ConfirmDialog(
            title = stringResource(R.string.logout_dialog_title),
            body = stringResource(R.string.logout_dialog_body),
            confirmLabel = stringResource(R.string.action_logout),
            cancelLabel = stringResource(R.string.action_cancel),
            onConfirm = onConfirmLogout,
            onDismiss = onCancelLogout,
        )
    }
}

@Composable
private fun LoadingContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = AppSpacing.pageMargin, vertical = AppSpacing.grid4),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.grid4),
    ) {
        SearchField(
            value = "",
            onValueChange = {},
            placeholder = stringResource(R.string.catalog_search_placeholder),
            enabled = false,
        )
        LoadingStatus(text = stringResource(R.string.catalog_loading))
        CatalogSkeleton()
    }
}

@Composable
private fun ErrorContent(onRetry: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        EmptyState(
            iconRes = R.drawable.ic_cloud_off,
            title = stringResource(R.string.catalog_error_title),
            body = stringResource(R.string.catalog_error_body),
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
private fun EmptyCatalogContent(onAdd: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        EmptyState(
            iconRes = R.drawable.ic_inventory,
            title = stringResource(R.string.catalog_empty_title),
            body = stringResource(R.string.catalog_empty_body),
            action = {
                PrimaryButton(
                    text = stringResource(R.string.catalog_add),
                    onClick = onAdd,
                    leadingIcon = painterResource(R.drawable.ic_add),
                    modifier = Modifier.widthIn(max = 240.dp),
                )
            },
        )
    }
}

@Composable
private fun NoResultsContent(
    query: String,
    onQueryChange: (String) -> Unit,
    onClearSearch: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .navigationBarsPadding()
            .padding(horizontal = AppSpacing.pageMargin, vertical = AppSpacing.grid4),
    ) {
        SearchField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = stringResource(R.string.catalog_search_placeholder),
            enabled = true,
            onClear = onClearSearch,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center,
        ) {
            EmptyState(
                iconRes = R.drawable.ic_search_off,
                title = stringResource(R.string.catalog_no_results_title, query),
                body = stringResource(R.string.catalog_no_results_body),
                iconBackground = MaterialTheme.colorScheme.secondaryContainer,
                iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                titleStyle = MaterialTheme.typography.titleMedium,
                bodyStyle = MaterialTheme.typography.bodyMedium,
                action = {
                    SecondaryOutlinedButton(
                        text = stringResource(R.string.catalog_clear_search),
                        onClick = onClearSearch,
                    )
                },
            )
        }
    }
}

@Composable
private fun CatalogListContent(
    state: CatalogUiState,
    onQueryChange: (String) -> Unit,
    onClearSearch: () -> Unit,
    onAdd: () -> Unit,
    onOpenDetail: (String) -> Unit,
) {
    val listState = rememberLazyListState()
    val countText = pluralStringResource(
        R.plurals.catalog_result_count,
        state.filteredItems.size,
        state.filteredItems.size,
    )
    val listDescription = stringResource(R.string.catalog_list_description)
    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .semantics { contentDescription = "$listDescription, $countText" },
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = AppSpacing.pageMargin,
            end = AppSpacing.pageMargin,
            top = AppSpacing.grid4,
            bottom = AppSpacing.grid6,
        ),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.grid3),
    ) {
        item(key = "search") {
            SearchField(
                value = state.query,
                onValueChange = onQueryChange,
                placeholder = stringResource(R.string.catalog_search_placeholder),
                enabled = true,
                onClear = onClearSearch,
            )
        }
        item(key = "add") {
            Spacer(Modifier.height(AppSpacing.grid1))
            PrimaryButton(
                text = stringResource(R.string.catalog_add),
                onClick = onAdd,
                leadingIcon = painterResource(R.drawable.ic_add),
            )
        }
        item(key = "list-top-space") {
            Spacer(Modifier.height(AppSpacing.grid1))
        }
        items(items = state.filteredItems, key = { it.id }) { hewan ->
            CatalogCard(
                hewan = hewan,
                onClick = { onOpenDetail(hewan.id) },
            )
        }
    }
}
