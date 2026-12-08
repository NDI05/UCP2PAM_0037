package com.nusadataindonesia.ucp2_pam.ui.previews

import androidx.activity.OnBackPressedDispatcher
import androidx.activity.OnBackPressedDispatcherOwner
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import com.nusadataindonesia.ucp2_pam.data.DemoFixtures
import com.nusadataindonesia.ucp2_pam.data.model.Hewan
import com.nusadataindonesia.ucp2_pam.data.model.StatusTernak
import com.nusadataindonesia.ucp2_pam.domain.JenisPilihan
import com.nusadataindonesia.ucp2_pam.domain.FormFieldError
import com.nusadataindonesia.ucp2_pam.ui.catalog.CatalogScreen
import com.nusadataindonesia.ucp2_pam.ui.catalog.CatalogUiState
import com.nusadataindonesia.ucp2_pam.ui.detail.DetailScreen
import com.nusadataindonesia.ucp2_pam.ui.detail.DetailUiState
import com.nusadataindonesia.ucp2_pam.ui.form.FormMode
import com.nusadataindonesia.ucp2_pam.ui.form.HewanFormScreen
import com.nusadataindonesia.ucp2_pam.ui.form.HewanFormUiState
import com.nusadataindonesia.ucp2_pam.ui.login.LoginScreen
import com.nusadataindonesia.ucp2_pam.ui.login.LoginUiState
import com.nusadataindonesia.ucp2_pam.ui.theme.Ucp2PAMTheme
import java.time.LocalDate

/**
 * Pratinjau debug untuk 15 frame Stitch TernakKu.
 * File ini hanya ada di source set debug dan tidak ikut build release.
 */
private object PreviewHewan {
    val list: List<Hewan> = DemoFixtures.hewan()
    val sapiLembu: Hewan = list.first()
    val domba: Hewan = Hewan(
        id = "5",
        nama = "Domba Priangan",
        jenis = "Domba Lokal",
        harga = 5_000_000L,
        status = StatusTernak.TERJUAL,
        tanggalLahir = LocalDate.of(2026, 12, 15),
    )
}

private class PreviewBackDispatcherOwner : OnBackPressedDispatcherOwner, LifecycleOwner {
    override val lifecycle: Lifecycle = LifecycleRegistry(this)
    override val onBackPressedDispatcher = OnBackPressedDispatcher()
}

@Composable
private fun PreviewFrame(content: @Composable () -> Unit) {
    val backOwner = remember { PreviewBackDispatcherOwner() }
    CompositionLocalProvider(LocalOnBackPressedDispatcherOwner provides backOwner) {
        Ucp2PAMTheme {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
            ) {
                content()
            }
        }
    }
}

@Preview(
    name = "01 Masuk",
    group = "TernakKu Stitch",
    showBackground = true,
    widthDp = 393,
    heightDp = 873,
)
@Composable
private fun PreviewMasuk() {
    PreviewFrame {
        LoginScreen(
            state = LoginUiState(),
            sessionExpired = false,
            onEmailChange = {},
            onPasswordChange = {},
            onTogglePassword = {},
            onRegister = {},
            onSubmit = {},
        )
    }
}

@Preview(
    name = "02 Masuk validasi gagal",
    group = "TernakKu Stitch",
    showBackground = true,
    widthDp = 393,
    heightDp = 873,
)
@Composable
private fun PreviewMasukValidasiGagal() {
    PreviewFrame {
        LoginScreen(
            state = LoginUiState(
                email = "bukan-email",
                password = "",
                emailError = true,
                passwordError = true,
            ),
            sessionExpired = false,
            onEmailChange = {},
            onPasswordChange = {},
            onTogglePassword = {},
            onRegister = {},
            onSubmit = {},
        )
    }
}

@Preview(
    name = "03 Katalog",
    group = "TernakKu Stitch",
    showBackground = true,
    widthDp = 393,
    heightDp = 873,
)
@Composable
private fun PreviewKatalog() {
    PreviewFrame {
        CatalogScreen(
            state = CatalogUiState(
                isLoading = false,
                items = PreviewHewan.list,
                hasLoadedOnce = true,
            ),
            onQueryChange = {},
            onClearSearch = {},
            onRetry = {},
            onAdd = {},
            onOpenDetail = {},
            onLogout = {},
            onCancelLogout = {},
            onConfirmLogout = {},
        )
    }
}

@Preview(
    name = "04 Katalog loading",
    group = "TernakKu Stitch",
    showBackground = true,
    widthDp = 393,
    heightDp = 873,
)
@Composable
private fun PreviewKatalogLoading() {
    PreviewFrame {
        CatalogScreen(
            state = CatalogUiState(isLoading = true),
            onQueryChange = {},
            onClearSearch = {},
            onRetry = {},
            onAdd = {},
            onOpenDetail = {},
            onLogout = {},
            onCancelLogout = {},
            onConfirmLogout = {},
        )
    }
}

@Preview(
    name = "05 Katalog gagal memuat",
    group = "TernakKu Stitch",
    showBackground = true,
    widthDp = 393,
    heightDp = 873,
)
@Composable
private fun PreviewKatalogGagalMemuat() {
    PreviewFrame {
        CatalogScreen(
            state = CatalogUiState(
                isLoading = false,
                loadFailed = true,
                hasLoadedOnce = true,
            ),
            onQueryChange = {},
            onClearSearch = {},
            onRetry = {},
            onAdd = {},
            onOpenDetail = {},
            onLogout = {},
            onCancelLogout = {},
            onConfirmLogout = {},
        )
    }
}

@Preview(
    name = "06 Katalog kosong",
    group = "TernakKu Stitch",
    showBackground = true,
    widthDp = 393,
    heightDp = 873,
)
@Composable
private fun PreviewKatalogKosong() {
    PreviewFrame {
        CatalogScreen(
            state = CatalogUiState(
                isLoading = false,
                items = emptyList(),
                hasLoadedOnce = true,
            ),
            onQueryChange = {},
            onClearSearch = {},
            onRetry = {},
            onAdd = {},
            onOpenDetail = {},
            onLogout = {},
            onCancelLogout = {},
            onConfirmLogout = {},
        )
    }
}

@Preview(
    name = "07 Katalog tidak ada hasil",
    group = "TernakKu Stitch",
    showBackground = true,
    widthDp = 393,
    heightDp = 873,
)
@Composable
private fun PreviewKatalogTidakAdaHasil() {
    PreviewFrame {
        CatalogScreen(
            state = CatalogUiState(
                isLoading = false,
                items = PreviewHewan.list,
                query = "zzz",
                hasLoadedOnce = true,
            ),
            onQueryChange = {},
            onClearSearch = {},
            onRetry = {},
            onAdd = {},
            onOpenDetail = {},
            onLogout = {},
            onCancelLogout = {},
            onConfirmLogout = {},
        )
    }
}

@Preview(
    name = "08 Detail",
    group = "TernakKu Stitch",
    showBackground = true,
    widthDp = 393,
    heightDp = 873,
)
@Composable
private fun PreviewDetail() {
    PreviewFrame {
        DetailScreen(
            state = DetailUiState(
                isLoading = false,
                hewan = PreviewHewan.domba,
                hasLoadedOnce = true,
            ),
            onBack = {},
            onEdit = {},
            onRetry = {},
            onRequestDelete = {},
            onCancelDelete = {},
            onConfirmDelete = {},
        )
    }
}

@Preview(
    name = "09 Detail tidak ditemukan",
    group = "TernakKu Stitch",
    showBackground = true,
    widthDp = 393,
    heightDp = 873,
)
@Composable
private fun PreviewDetailTidakDitemukan() {
    PreviewFrame {
        DetailScreen(
            state = DetailUiState(
                isLoading = false,
                isNotFound = true,
                hasLoadedOnce = true,
            ),
            onBack = {},
            onEdit = {},
            onRetry = {},
            onRequestDelete = {},
            onCancelDelete = {},
            onConfirmDelete = {},
        )
    }
}

@Preview(
    name = "10 Tambah",
    group = "TernakKu Stitch",
    showBackground = true,
    widthDp = 393,
    heightDp = 873,
)
@Composable
private fun PreviewTambah() {
    PreviewFrame {
        PreviewForm(HewanFormUiState(mode = FormMode.ADD))
    }
}

@Preview(
    name = "11 Tambah validasi gagal",
    group = "TernakKu Stitch",
    showBackground = true,
    widthDp = 393,
    heightDp = 873,
)
@Composable
private fun PreviewTambahValidasiGagal() {
    PreviewFrame {
        PreviewForm(
            HewanFormUiState(
                mode = FormMode.ADD,
                nama = "",
                jenisPilihan = null,
                hargaRaw = "",
                nameError = FormFieldError.NAME_REQUIRED,
                typeError = FormFieldError.TYPE_REQUIRED,
                priceError = FormFieldError.PRICE_EMPTY,
            ),
        )
    }
}

@Preview(
    name = "12 Edit",
    group = "TernakKu Stitch",
    showBackground = true,
    widthDp = 393,
    heightDp = 873,
)
@Composable
private fun PreviewEdit() {
    PreviewFrame {
        PreviewForm(
            HewanFormUiState(
                mode = FormMode.EDIT,
                isLoading = false,
                hasLoadedOnce = true,
                nama = PreviewHewan.sapiLembu.nama,
                jenisPilihan = JenisPilihan.SAPI,
                hargaRaw = PreviewHewan.sapiLembu.harga.toString(),
                tanggalLahir = PreviewHewan.sapiLembu.tanggalLahir,
                status = PreviewHewan.sapiLembu.status,
            ),
        )
    }
}

@Preview(
    name = "13 Konfirmasi hapus",
    group = "TernakKu Stitch",
    showBackground = true,
    widthDp = 393,
    heightDp = 873,
)
@Composable
private fun PreviewKonfirmasiHapus() {
    PreviewFrame {
        DetailScreen(
            state = DetailUiState(
                isLoading = false,
                hewan = PreviewHewan.domba,
                hasLoadedOnce = true,
                showDeleteDialog = true,
            ),
            onBack = {},
            onEdit = {},
            onRetry = {},
            onRequestDelete = {},
            onCancelDelete = {},
            onConfirmDelete = {},
        )
    }
}

@Preview(
    name = "14 Konfirmasi keluar",
    group = "TernakKu Stitch",
    showBackground = true,
    widthDp = 393,
    heightDp = 873,
)
@Composable
private fun PreviewKonfirmasiKeluar() {
    PreviewFrame {
        CatalogScreen(
            state = CatalogUiState(
                isLoading = false,
                items = PreviewHewan.list,
                hasLoadedOnce = true,
                showLogoutDialog = true,
            ),
            onQueryChange = {},
            onClearSearch = {},
            onRetry = {},
            onAdd = {},
            onOpenDetail = {},
            onLogout = {},
            onCancelLogout = {},
            onConfirmLogout = {},
        )
    }
}

@Preview(
    name = "15 Sesi berakhir",
    group = "TernakKu Stitch",
    showBackground = true,
    widthDp = 393,
    heightDp = 873,
)
@Composable
private fun PreviewSesiBerakhir() {
    PreviewFrame {
        LoginScreen(
            state = LoginUiState(),
            sessionExpired = true,
            onEmailChange = {},
            onPasswordChange = {},
            onTogglePassword = {},
            onRegister = {},
            onSubmit = {},
        )
    }
}

@Composable
private fun PreviewForm(state: HewanFormUiState) {
    HewanFormScreen(
        state = state,
        onBack = {},
        onNamaChange = {},
        onJenisSelected = {},
        onJenisLainnyaChange = {},
        onHargaChange = {},
        onTanggalChange = {},
        onDatePickerOpened = {},
        onStatusChange = {},
        onRetryLoad = {},
        onSubmit = {},
    )
}
