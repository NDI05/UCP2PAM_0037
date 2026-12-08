package com.nusadataindonesia.ucp2_pam.ui.form

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nusadataindonesia.ucp2_pam.AppContainer
import com.nusadataindonesia.ucp2_pam.R
import com.nusadataindonesia.ucp2_pam.data.model.StatusTernak
import com.nusadataindonesia.ucp2_pam.domain.FormFieldError
import com.nusadataindonesia.ucp2_pam.domain.HewanFormValidator
import com.nusadataindonesia.ucp2_pam.domain.JenisPilihan
import com.nusadataindonesia.ucp2_pam.domain.TernakDates
import com.nusadataindonesia.ucp2_pam.domain.TernakFormatters
import com.nusadataindonesia.ucp2_pam.ui.components.AppTextField
import com.nusadataindonesia.ucp2_pam.ui.components.AppTopBar
import com.nusadataindonesia.ucp2_pam.ui.components.DateField
import com.nusadataindonesia.ucp2_pam.ui.components.DropdownField
import com.nusadataindonesia.ucp2_pam.ui.components.DropdownOption
import com.nusadataindonesia.ucp2_pam.ui.components.EmptyState
import com.nusadataindonesia.ucp2_pam.ui.components.ErrorBanner
import com.nusadataindonesia.ucp2_pam.ui.components.LoadingStatus
import com.nusadataindonesia.ucp2_pam.ui.components.PriceField
import com.nusadataindonesia.ucp2_pam.ui.components.PrimaryButton
import com.nusadataindonesia.ucp2_pam.ui.components.StatusSegmented
import com.nusadataindonesia.ucp2_pam.ui.components.statusLabel
import com.nusadataindonesia.ucp2_pam.ui.theme.AppSpacing
import java.time.LocalDate

@Composable
fun AddHewanRoute(
    container: AppContainer,
    onBack: () -> Unit,
    onSaved: () -> Unit,
) {
    val viewModel: HewanFormViewModel = viewModel(
        key = "form-add",
        factory = HewanFormViewModel.factory(container, FormMode.ADD),
    )
    FormRoute(
        viewModel = viewModel,
        onBack = onBack,
        onSaved = onSaved,
    )
}

@Composable
fun EditHewanRoute(
    container: AppContainer,
    hewanId: String,
    onBack: () -> Unit,
    onSaved: () -> Unit,
) {
    val viewModel: HewanFormViewModel = viewModel(
        key = "form-edit-$hewanId",
        factory = HewanFormViewModel.factory(container, FormMode.EDIT, hewanId),
    )
    FormRoute(
        viewModel = viewModel,
        onBack = onBack,
        onSaved = onSaved,
    )
}

@Composable
private fun FormRoute(
    viewModel: HewanFormViewModel,
    onBack: () -> Unit,
    onSaved: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.onScreenShown() }
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            if (event == FormEvent.Saved) onSaved()
        }
    }
    HewanFormScreen(
        state = state,
        onBack = onBack,
        onNamaChange = viewModel::onNamaChange,
        onJenisSelected = viewModel::onJenisSelected,
        onJenisLainnyaChange = viewModel::onJenisLainnyaChange,
        onHargaChange = viewModel::onHargaChange,
        onTanggalChange = viewModel::onTanggalChange,
        onDatePickerOpened = viewModel::refreshToday,
        onStatusChange = viewModel::onStatusChange,
        onRetryLoad = viewModel::retryLoad,
        onSubmit = viewModel::submit,
    )
}

@Composable
fun HewanFormScreen(
    state: HewanFormUiState,
    onBack: () -> Unit,
    onNamaChange: (String) -> Unit,
    onJenisSelected: (JenisPilihan) -> Unit,
    onJenisLainnyaChange: (String) -> Unit,
    onHargaChange: (String) -> Unit,
    onTanggalChange: (LocalDate?) -> Unit,
    onDatePickerOpened: () -> Unit,
    onStatusChange: (StatusTernak) -> Unit,
    onRetryLoad: () -> Unit,
    onSubmit: () -> Unit,
) {
    val title = stringResource(
        if (state.isEdit) R.string.edit_title else R.string.add_title,
    )
    val backDescription = stringResource(
        if (state.isEdit) R.string.form_back_edit_description else R.string.form_back_add_description,
    )

    Scaffold(
        topBar = {
            AppTopBar(
                title = title,
                onBack = onBack,
                backContentDescription = backDescription,
            )
        },
        bottomBar = {
            if (state.hasLoadedOnce && !state.isLoading && !state.isNotFound && !state.loadFailed) {
                FormBottomBar(
                    isSaving = state.isSaving,
                    isEdit = state.isEdit,
                    onSubmit = onSubmit,
                )
            }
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
                state.isLoading -> FormLoading()
                state.isNotFound -> FormNotFound(onBack = onBack)
                state.loadFailed -> FormLoadFailed(onRetry = onRetryLoad)
                else -> FormContent(
                    state = state,
                    onNamaChange = onNamaChange,
                    onJenisSelected = onJenisSelected,
                    onJenisLainnyaChange = onJenisLainnyaChange,
                    onHargaChange = onHargaChange,
                    onTanggalChange = onTanggalChange,
                    onDatePickerOpened = onDatePickerOpened,
                    onStatusChange = onStatusChange,
                )
            }
        }
    }
}

@Composable
private fun FormContent(
    state: HewanFormUiState,
    onNamaChange: (String) -> Unit,
    onJenisSelected: (JenisPilihan) -> Unit,
    onJenisLainnyaChange: (String) -> Unit,
    onHargaChange: (String) -> Unit,
    onTanggalChange: (LocalDate?) -> Unit,
    onDatePickerOpened: () -> Unit,
    onStatusChange: (StatusTernak) -> Unit,
) {
    val scrollState = rememberScrollState()
    var jenisExpanded by rememberSaveable { mutableStateOf(false) }
    var statusExpanded by rememberSaveable { mutableStateOf(false) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(state.saveFailed) {
        if (state.saveFailed) scrollState.animateScrollTo(0)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(
                start = AppSpacing.pageMargin,
                end = AppSpacing.pageMargin,
                top = AppSpacing.grid4,
                bottom = AppSpacing.grid6,
            ),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.grid4),
    ) {
        if (state.saveFailed) {
            ErrorBanner(message = stringResource(R.string.form_save_failed))
        }

        AppTextField(
            value = state.nama,
            onValueChange = onNamaChange,
            label = stringResource(R.string.form_name_label),
            placeholder = stringResource(R.string.form_name_placeholder),
            errorText = fieldErrorText(state.nameError),
            enabled = !state.isSaving,
        )

        val jenisOptions = JenisPilihan.entries.map { pilihan ->
            DropdownOption(
                label = pilihan.labelText(),
                selected = state.jenisPilihan == pilihan,
                onClick = { onJenisSelected(pilihan) },
            )
        }
        DropdownField(
            label = stringResource(R.string.form_type_label),
            selectedText = state.jenisPilihan?.labelText(),
            placeholder = stringResource(R.string.form_type_placeholder),
            options = jenisOptions,
            expanded = jenisExpanded,
            onExpandedChange = { jenisExpanded = it },
            errorText = if (state.typeError == FormFieldError.TYPE_REQUIRED) {
                stringResource(R.string.form_error_type_required)
            } else {
                null
            },
            enabled = !state.isSaving,
            contentDescription = stringResource(R.string.form_type_dropdown_description),
        )

        if (state.jenisPilihan == JenisPilihan.LAINNYA) {
            AppTextField(
                value = state.jenisLainnya,
                onValueChange = onJenisLainnyaChange,
                label = stringResource(R.string.form_type_custom_label),
                placeholder = stringResource(R.string.form_type_custom_placeholder),
                errorText = fieldErrorText(state.typeError),
                enabled = !state.isSaving,
            )
        }

        PriceField(
            value = state.hargaRaw,
            onValueChange = onHargaChange,
            label = stringResource(R.string.form_price_label),
            placeholder = stringResource(R.string.form_price_placeholder),
            errorText = fieldErrorText(state.priceError),
            enabled = !state.isSaving,
        )

        val dateText = TernakFormatters.formatTanggal(state.tanggalLahir, "")
        val datePlaceholder = stringResource(R.string.form_birth_date_placeholder)
        DateField(
            valueText = dateText,
            hasValue = state.tanggalLahir != null,
            label = stringResource(R.string.form_birth_date_label),
            placeholder = datePlaceholder,
            supportingText = stringResource(R.string.form_birth_date_hint),
            clearLabel = stringResource(R.string.form_date_clear),
            onPick = {
                onDatePickerOpened()
                showDatePicker = true
            },
            onClear = { onTanggalChange(null) },
            errorText = fieldErrorText(state.dateError),
            accessibilityDescription = stringResource(
                R.string.form_birth_date_field_description,
                if (state.tanggalLahir != null) dateText else datePlaceholder,
            ),
        )

        if (state.isEdit) {
            StatusSegmented(
                selected = state.status,
                onSelect = onStatusChange,
                label = stringResource(R.string.form_status_label),
            )
        } else {
            val statusOptions = StatusTernak.entries.map { status ->
                DropdownOption(
                    label = status.labelText(),
                    selected = state.status == status,
                    onClick = { onStatusChange(status) },
                )
            }
            DropdownField(
                label = stringResource(R.string.form_status_label),
                selectedText = state.status.labelText(),
                placeholder = stringResource(R.string.form_status_label),
                options = statusOptions,
                expanded = statusExpanded,
                onExpandedChange = { statusExpanded = it },
                enabled = !state.isSaving,
                contentDescription = stringResource(R.string.form_status_dropdown_description),
            )
        }
    }

    if (showDatePicker) {
        DatePickerModal(
            initialDate = state.tanggalLahir,
            maxDate = state.today,
            onDismiss = { showDatePicker = false },
            onConfirm = { date ->
                onTanggalChange(date)
                showDatePicker = false
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DatePickerModal(
    initialDate: LocalDate?,
    maxDate: LocalDate,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate?) -> Unit,
) {
    val selectableDates = remember(maxDate) {
        object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                !TernakDates.fromUtcMillis(utcTimeMillis).isAfter(maxDate)

            override fun isSelectableYear(year: Int): Boolean = year <= maxDate.year
        }
    }
    val pickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialDate?.let(TernakDates::toUtcMillis),
        initialDisplayedMonthMillis = TernakDates.toUtcMillis(initialDate ?: maxDate),
        yearRange = 1900..maxDate.year,
        selectableDates = selectableDates,
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val date = pickerState.selectedDateMillis?.let(TernakDates::fromUtcMillis)
                    onConfirm(date)
                },
            ) {
                Text(text = stringResource(R.string.form_date_pick))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.action_cancel))
            }
        },
    ) {
        DatePicker(
            state = pickerState,
            title = {
                Text(
                    text = stringResource(R.string.form_birth_date_placeholder),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(start = AppSpacing.grid6, top = AppSpacing.grid4),
                )
            },
            showModeToggle = false,
        )
    }
}

@Composable
private fun FormBottomBar(isSaving: Boolean, isEdit: Boolean, onSubmit: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding(),
        ) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Box(
                modifier = Modifier.padding(
                    horizontal = AppSpacing.pageMargin,
                    vertical = AppSpacing.grid4,
                ),
            ) {
                PrimaryButton(
                    text = stringResource(
                        if (isEdit) R.string.form_save_changes else R.string.form_save,
                    ),
                    onClick = onSubmit,
                    enabled = !isSaving,
                    loading = isSaving,
                    loadingText = stringResource(R.string.form_saving),
                )
            }
        }
    }
}

@Composable
private fun FormLoading() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .padding(AppSpacing.pageMargin),
        contentAlignment = Alignment.Center,
    ) {
        LoadingStatus(
            text = stringResource(R.string.form_loading),
            modifier = Modifier.widthIn(max = 240.dp),
        )
    }
}

@Composable
private fun FormNotFound(onBack: () -> Unit) {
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
private fun FormLoadFailed(onRetry: () -> Unit) {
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
private fun JenisPilihan.labelText(): String = stringResource(labelRes())

@Composable
private fun StatusTernak.labelText(): String = statusLabel(this)

@StringRes
private fun JenisPilihan.labelRes(): Int = when (this) {
    JenisPilihan.SAPI -> R.string.type_sapi
    JenisPilihan.KAMBING -> R.string.type_kambing
    JenisPilihan.DOMBA -> R.string.type_domba
    JenisPilihan.KERBAU -> R.string.type_kerbau
    JenisPilihan.LAINNYA -> R.string.type_lainnya
}

@Composable
private fun fieldErrorText(error: FormFieldError?): String? = when (error) {
    FormFieldError.NAME_REQUIRED -> stringResource(R.string.form_error_name_required)
    FormFieldError.NAME_TOO_LONG ->
        stringResource(R.string.form_error_name_too_long, HewanFormValidator.MAX_TEXT_LENGTH)
    FormFieldError.CUSTOM_TYPE_REQUIRED -> stringResource(R.string.form_error_custom_type_required)
    FormFieldError.CUSTOM_TYPE_TOO_LONG ->
        stringResource(R.string.form_error_custom_type_too_long, HewanFormValidator.MAX_TEXT_LENGTH)
    FormFieldError.PRICE_EMPTY -> stringResource(R.string.form_error_price_empty)
    FormFieldError.PRICE_INVALID -> stringResource(R.string.form_error_price_invalid)
    FormFieldError.PRICE_NOT_POSITIVE -> stringResource(R.string.form_error_price_positive)
    FormFieldError.PRICE_TOO_LARGE -> stringResource(R.string.form_error_price_too_large)
    FormFieldError.DATE_IN_FUTURE -> stringResource(R.string.form_error_birth_date_future)
    FormFieldError.DATE_SERVER_REJECTED -> stringResource(R.string.form_error_birth_date_server)
    FormFieldError.TYPE_REQUIRED,
    null -> null
}
