package com.nusadataindonesia.ucp2_pam.ui.form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.nusadataindonesia.ucp2_pam.AppContainer
import com.nusadataindonesia.ucp2_pam.R
import com.nusadataindonesia.ucp2_pam.core.SnackbarController
import com.nusadataindonesia.ucp2_pam.data.HewanRepository
import com.nusadataindonesia.ucp2_pam.data.model.DataResult
import com.nusadataindonesia.ucp2_pam.data.model.FailureKind
import com.nusadataindonesia.ucp2_pam.data.model.HewanInput
import com.nusadataindonesia.ucp2_pam.data.model.StatusTernak
import com.nusadataindonesia.ucp2_pam.domain.FormFieldError
import com.nusadataindonesia.ucp2_pam.domain.HewanFormValidator
import com.nusadataindonesia.ucp2_pam.domain.JenisPilihan
import java.time.LocalDate
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

enum class FormMode {
    ADD,
    EDIT,
}

data class HewanFormUiState(
    val mode: FormMode,
    val isLoading: Boolean = mode == FormMode.EDIT,
    val loadFailed: Boolean = false,
    val isNotFound: Boolean = false,
    val hasLoadedOnce: Boolean = mode == FormMode.ADD,
    val nama: String = "",
    val jenisPilihan: JenisPilihan? = null,
    val jenisLainnya: String = "",
    val hargaRaw: String = "",
    val tanggalLahir: LocalDate? = null,
    val status: StatusTernak = StatusTernak.TERSEDIA,
    val nameError: FormFieldError? = null,
    val typeError: FormFieldError? = null,
    val priceError: FormFieldError? = null,
    val isSaving: Boolean = false,
    val saveFailed: Boolean = false,
) {
    val isEdit: Boolean
        get() = mode == FormMode.EDIT
}

sealed interface FormEvent {
    data object Saved : FormEvent
}

class HewanFormViewModel(
    private val repository: HewanRepository,
    private val snackbarController: SnackbarController,
    private val mode: FormMode,
    private val hewanId: String?,
) : ViewModel() {

    private val _state = MutableStateFlow(HewanFormUiState(mode = mode))
    val state: StateFlow<HewanFormUiState> = _state.asStateFlow()

    private val eventChannel = Channel<FormEvent>(Channel.BUFFERED)
    val events: Flow<FormEvent> = eventChannel.receiveAsFlow()

    private var loadJob: Job? = null
    private var saveJob: Job? = null

    fun onScreenShown() {
        if (mode == FormMode.EDIT && !_state.value.hasLoadedOnce) {
            load()
        }
    }

    fun retryLoad() = load()

    fun onNamaChange(value: String) {
        _state.value = _state.value.copy(nama = value, nameError = null, saveFailed = false)
    }

    fun onJenisSelected(pilihan: JenisPilihan) {
        _state.value = _state.value.copy(
            jenisPilihan = pilihan,
            jenisLainnya = if (pilihan == JenisPilihan.LAINNYA) {
                _state.value.jenisLainnya
            } else {
                ""
            },
            typeError = null,
            saveFailed = false,
        )
    }

    fun onJenisLainnyaChange(value: String) {
        _state.value = _state.value.copy(
            jenisLainnya = value,
            typeError = null,
            saveFailed = false,
        )
    }

    fun onHargaChange(value: String) {
        _state.value = _state.value.copy(hargaRaw = value, priceError = null, saveFailed = false)
    }

    fun onTanggalChange(value: LocalDate?) {
        _state.value = _state.value.copy(tanggalLahir = value, saveFailed = false)
    }

    fun onStatusChange(value: StatusTernak) {
        _state.value = _state.value.copy(status = value, saveFailed = false)
    }

    fun submit() {
        val current = _state.value
        if (current.isSaving || current.isLoading || !current.hasLoadedOnce) return

        val validation = HewanFormValidator.validate(
            nama = current.nama,
            jenisPilihan = current.jenisPilihan,
            jenisLainnya = current.jenisLainnya,
            hargaRaw = current.hargaRaw,
        )
        if (!validation.isValid) {
            _state.value = current.copy(
                nameError = validation.nameError,
                typeError = validation.typeError,
                priceError = validation.priceError,
            )
            return
        }
        val input = HewanFormValidator.toInput(
            nama = current.nama,
            jenisPilihan = current.jenisPilihan,
            jenisLainnya = current.jenisLainnya,
            hargaRaw = current.hargaRaw,
            status = current.status,
            tanggalLahir = current.tanggalLahir,
        ) ?: return

        _state.value = current.copy(isSaving = true, saveFailed = false)
        saveJob = viewModelScope.launch {
            val result = if (mode == FormMode.ADD) {
                repository.tambah(input)
            } else {
                repository.ubah(requireNotNull(hewanId), input)
            }
            when (result) {
                is DataResult.Success -> {
                    _state.value = _state.value.copy(isSaving = false)
                    snackbarController.show(
                        if (mode == FormMode.ADD) R.string.snackbar_added else R.string.snackbar_updated,
                    )
                    eventChannel.send(FormEvent.Saved)
                }

                is DataResult.Failure -> {
                    _state.value = _state.value.copy(
                        isSaving = false,
                        saveFailed = result.kind != FailureKind.UNAUTHORIZED,
                    )
                }
            }
        }
    }

    private fun load() {
        if (loadJob?.isActive == true || mode != FormMode.EDIT) return
        val id = hewanId ?: return
        _state.value = _state.value.copy(isLoading = true, loadFailed = false, isNotFound = false)
        loadJob = viewModelScope.launch {
            when (val result = repository.getDetail(id)) {
                is DataResult.Success -> {
                    val hewan = result.data
                    val preset = JenisPilihan.fromWire(hewan.jenis)
                    _state.value = _state.value.copy(
                        isLoading = false,
                        loadFailed = false,
                        isNotFound = false,
                        hasLoadedOnce = true,
                        nama = hewan.nama,
                        jenisPilihan = preset ?: JenisPilihan.LAINNYA,
                        jenisLainnya = if (preset == null) hewan.jenis else "",
                        hargaRaw = hewan.harga.toString(),
                        tanggalLahir = hewan.tanggalLahir,
                        status = hewan.status,
                    )
                }

                is DataResult.Failure -> {
                    _state.value = when (result.kind) {
                        FailureKind.NOT_FOUND -> _state.value.copy(
                            isLoading = false,
                            isNotFound = true,
                            loadFailed = false,
                            hasLoadedOnce = true,
                        )

                        FailureKind.UNAUTHORIZED -> _state.value.copy(
                            isLoading = false,
                            hasLoadedOnce = true,
                        )

                        else -> _state.value.copy(
                            isLoading = false,
                            loadFailed = true,
                            hasLoadedOnce = true,
                        )
                    }
                }
            }
        }
    }

    companion object {
        fun factory(
            container: AppContainer,
            mode: FormMode,
            hewanId: String? = null,
        ) = viewModelFactory {
            initializer {
                HewanFormViewModel(
                    repository = container.repository,
                    snackbarController = container.snackbarController,
                    mode = mode,
                    hewanId = hewanId,
                )
            }
        }
    }
}
