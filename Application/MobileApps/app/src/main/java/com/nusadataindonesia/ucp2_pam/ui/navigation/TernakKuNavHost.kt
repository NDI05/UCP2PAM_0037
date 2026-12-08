package com.nusadataindonesia.ucp2_pam.ui.navigation

import android.net.Uri
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nusadataindonesia.ucp2_pam.AppContainer
import com.nusadataindonesia.ucp2_pam.data.SessionEndReason
import com.nusadataindonesia.ucp2_pam.ui.catalog.CatalogRoute
import com.nusadataindonesia.ucp2_pam.ui.catalog.CatalogViewModel
import com.nusadataindonesia.ucp2_pam.ui.detail.DetailRoute
import com.nusadataindonesia.ucp2_pam.ui.detail.DetailViewModel
import com.nusadataindonesia.ucp2_pam.ui.form.AddHewanRoute
import com.nusadataindonesia.ucp2_pam.ui.form.EditHewanRoute
import com.nusadataindonesia.ucp2_pam.ui.login.LoginRoute
import com.nusadataindonesia.ucp2_pam.ui.login.LoginViewModel
import com.nusadataindonesia.ucp2_pam.ui.register.RegisterRoute
import com.nusadataindonesia.ucp2_pam.ui.register.RegisterViewModel

private object Routes {
    const val Login = "masuk"
    const val Register = "daftar"
    const val Catalog = "katalog"
    const val Detail = "detail/{id}"
    const val Add = "tambah"
    const val Edit = "edit/{id}"
    const val RegisteredEmailKey = "registered_email"

    fun detail(id: String): String = "detail/${Uri.encode(id)}"
    fun edit(id: String): String = "edit/${Uri.encode(id)}"
}

@Composable
fun TernakKuNavHost(
    authenticated: Boolean,
    sessionEndReason: SessionEndReason,
    container: AppContainer,
) {
    val navController = rememberNavController()
    val startDestination = if (authenticated) Routes.Catalog else Routes.Login

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = Modifier.fillMaxSize(),
    ) {
        if (!authenticated) {
            composable(Routes.Login) { entry ->
                val viewModel: LoginViewModel = viewModel(
                    factory = LoginViewModel.factory(container),
                )
                val registeredEmail by entry.savedStateHandle
                    .getStateFlow<String?>(Routes.RegisteredEmailKey, null)
                    .collectAsStateWithLifecycle()
                LoginRoute(
                    viewModel = viewModel,
                    sessionExpired = sessionEndReason == SessionEndReason.EXPIRED,
                    onRegister = { navController.navigate(Routes.Register) },
                    registeredEmail = registeredEmail,
                    onRegisteredNoticeShown = {
                        entry.savedStateHandle[Routes.RegisteredEmailKey] = null
                    },
                )
            }
            composable(Routes.Register) {
                val viewModel: RegisterViewModel = viewModel(
                    factory = RegisterViewModel.factory(container),
                )
                RegisterRoute(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onRegistered = { email ->
                        navController.previousBackStackEntry
                            ?.savedStateHandle
                            ?.set(Routes.RegisteredEmailKey, email)
                        navController.popBackStack()
                    },
                )
            }
        } else {
            composable(Routes.Catalog) {
                val viewModel: CatalogViewModel = viewModel(
                    factory = CatalogViewModel.factory(container),
                )
                CatalogRoute(
                    viewModel = viewModel,
                    onAdd = { navController.navigate(Routes.Add) },
                    onOpenDetail = { id -> navController.navigate(Routes.detail(id)) },
                )
            }
            composable(
                route = Routes.Detail,
                arguments = listOf(navArgument("id") { type = NavType.StringType }),
            ) { entry ->
                val hewanId = Uri.decode(entry.arguments?.getString("id").orEmpty())
                val viewModel: DetailViewModel = viewModel(
                    key = "detail-$hewanId",
                    factory = DetailViewModel.factory(container, hewanId),
                )
                DetailRoute(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onEdit = { navController.navigate(Routes.edit(hewanId)) },
                    onDeleted = {
                        navController.popBackStack(Routes.Catalog, inclusive = false)
                    },
                )
            }
            composable(Routes.Add) {
                AddHewanRoute(
                    container = container,
                    onBack = { navController.popBackStack() },
                    onSaved = {
                        navController.popBackStack(Routes.Catalog, inclusive = false)
                    },
                )
            }
            composable(
                route = Routes.Edit,
                arguments = listOf(navArgument("id") { type = NavType.StringType }),
            ) { entry ->
                val hewanId = Uri.decode(entry.arguments?.getString("id").orEmpty())
                EditHewanRoute(
                    container = container,
                    hewanId = hewanId,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() },
                )
            }
        }
    }
}
