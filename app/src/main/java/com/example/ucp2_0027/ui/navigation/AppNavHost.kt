package com.example.ucp2_0027.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ucp2_0027.ui.screens.auth.LoginScreen
import com.example.ucp2_0027.ui.screens.auth.RegisterScreen
import com.example.ucp2_0027.ui.screens.hewan.CatalogScreen
import com.example.ucp2_0027.ui.screens.hewan.DetailScreen
import com.example.ucp2_0027.ui.screens.hewan.FormScreen
import com.example.ucp2_0027.ui.viewmodel.AuthCheckState
import com.example.ucp2_0027.ui.viewmodel.AuthViewModel
import com.example.ucp2_0027.ui.viewmodel.HewanViewModel

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModel.Factory.provide(context)
    )
    val hewanViewModel: HewanViewModel = viewModel(
        factory = HewanViewModel.Factory.provide(context)
    )

    val authCheckState by authViewModel.authCheckState.collectAsState()
    val username by authViewModel.usernameFlow.collectAsState()
    val loginUiState by authViewModel.loginUiState.collectAsState()
    val registerUiState by authViewModel.registerUiState.collectAsState()

    val catalogUiState by hewanViewModel.catalogUiState.collectAsState()
    val allHewanList by hewanViewModel.hewanList.collectAsState()
    val filteredHewanList by hewanViewModel.filteredHewanList.collectAsState()
    val searchQuery by hewanViewModel.searchQuery.collectAsState()
    val statusFilter by hewanViewModel.statusFilter.collectAsState()
    val detailState by hewanViewModel.detailState.collectAsState()
    val mutationState by hewanViewModel.mutationState.collectAsState()
    val sessionExpired by hewanViewModel.sessionExpired.collectAsState()

    if (authCheckState == AuthCheckState.Loading) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Memuat sesi...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        return
    }

    val navController = rememberNavController()
    val initialStartDestination = rememberSaveable {
        if (authCheckState == AuthCheckState.Authenticated) {
            Screen.Catalog.route
        } else {
            Screen.Login.route
        }
    }
    var pendingAuthMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingCatalogMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingDetailMessage by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(sessionExpired) {
        if (sessionExpired) {
            hewanViewModel.consumeSessionExpired()
            pendingAuthMessage = "Sesi berakhir, silakan login kembali"
            authViewModel.logout()
        }
    }

    LaunchedEffect(authCheckState) {
        val currentRoute = navController.currentBackStackEntry?.destination?.route
        when (authCheckState) {
            AuthCheckState.Authenticated -> {
                hewanViewModel.loadAllHewan()
                if (currentRoute == Screen.Login.route || currentRoute == Screen.Register.route) {
                    navController.navigate(Screen.Catalog.route) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
            AuthCheckState.Unauthenticated -> {
                hewanViewModel.resetFilters()
                hewanViewModel.clearDetailState()
                hewanViewModel.resetMutationState()
                pendingCatalogMessage = null
                pendingDetailMessage = null
                if (currentRoute != Screen.Login.route && currentRoute != Screen.Register.route) {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
            else -> Unit
        }
    }

    NavHost(
        navController = navController,
        startDestination = initialStartDestination,
        modifier = modifier
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                uiState = loginUiState,
                snackbarMessage = pendingAuthMessage,
                onConsumeSnackbarMessage = { pendingAuthMessage = null },
                onLoginClick = { email, password ->
                    authViewModel.login(email, password)
                },
                onNavigateToRegister = {
                    authViewModel.resetLoginState()
                    authViewModel.resetRegisterState()
                    navController.navigate(Screen.Register.route)
                },
                onClearError = { authViewModel.clearLoginError() }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                uiState = registerUiState,
                onRegisterClick = { regUsername, email, password ->
                    authViewModel.register(regUsername, email, password)
                },
                onRegisterSuccess = { successMessage ->
                    pendingAuthMessage = successMessage
                    authViewModel.resetRegisterState()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToLogin = {
                    authViewModel.resetRegisterState()
                    navController.popBackStack()
                },
                onClearError = { authViewModel.clearRegisterError() }
            )
        }

        composable(Screen.Catalog.route) {
            CatalogScreen(
                username = username,
                catalogUiState = catalogUiState,
                hewanList = filteredHewanList,
                totalCount = allHewanList.size,
                searchQuery = searchQuery,
                selectedStatus = statusFilter,
                snackbarMessage = pendingCatalogMessage,
                onConsumeSnackbarMessage = { pendingCatalogMessage = null },
                onSearchQueryChange = { hewanViewModel.updateSearchQuery(it) },
                onStatusFilterChange = { hewanViewModel.updateStatusFilter(it) },
                onResetFilters = { hewanViewModel.resetFilters() },
                onRefresh = { hewanViewModel.loadAllHewan(isRefresh = true) },
                onHewanClick = { hewanId ->
                    hewanViewModel.resetMutationState()
                    navController.navigate(Screen.Detail.createRoute(hewanId))
                },
                onAddClick = {
                    hewanViewModel.resetMutationState()
                    navController.navigate(Screen.Form.createRoute())
                },
                onLogoutConfirm = {
                    authViewModel.logout()
                }
            )
        }

        composable(
            route = Screen.Detail.route,
            arguments = listOf(
                navArgument(Screen.Detail.ARG_HEWAN_ID) {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt(Screen.Detail.ARG_HEWAN_ID) ?: -1
            DetailScreen(
                hewanId = hewanId,
                detailState = detailState,
                mutationState = mutationState,
                snackbarMessage = pendingDetailMessage,
                onConsumeSnackbarMessage = { pendingDetailMessage = null },
                onLoadDetail = { id -> hewanViewModel.loadHewanById(id) },
                onNavigateBack = {
                    hewanViewModel.resetMutationState()
                    navController.popBackStack()
                },
                onEditClick = { id ->
                    hewanViewModel.resetMutationState()
                    navController.navigate(Screen.Form.createRoute(id))
                },
                onDeleteConfirm = { id ->
                    hewanViewModel.deleteHewan(id)
                },
                onDeleteSuccess = { message ->
                    pendingCatalogMessage = message
                    hewanViewModel.resetMutationState()
                    hewanViewModel.clearDetailState()
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.Form.route,
            arguments = listOf(
                navArgument(Screen.Form.ARG_HEWAN_ID) {
                    type = NavType.IntType
                    defaultValue = Screen.Form.DEFAULT_HEWAN_ID
                }
            )
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments
                ?.getInt(Screen.Form.ARG_HEWAN_ID)
                ?: Screen.Form.DEFAULT_HEWAN_ID
            val isEditMode = hewanId != Screen.Form.DEFAULT_HEWAN_ID
            FormScreen(
                hewanId = hewanId,
                detailState = detailState,
                mutationState = mutationState,
                onLoadDetail = { id -> hewanViewModel.loadHewanById(id) },
                onSubmitCreate = { nama, jenis, tanggalLahir, hargaText, status ->
                    hewanViewModel.createHewan(nama, jenis, tanggalLahir, hargaText, status)
                },
                onSubmitUpdate = { id, nama, jenis, tanggalLahir, hargaText, status ->
                    hewanViewModel.updateHewan(id, nama, jenis, tanggalLahir, hargaText, status)
                },
                onSaveSuccess = { message ->
                    if (isEditMode) {
                        pendingDetailMessage = message
                    } else {
                        pendingCatalogMessage = message
                    }
                    hewanViewModel.resetMutationState()
                    navController.popBackStack()
                },
                onClearError = { hewanViewModel.clearMutationError() },
                onNavigateBack = {
                    hewanViewModel.resetMutationState()
                    navController.popBackStack()
                }
            )
        }
    }
}
