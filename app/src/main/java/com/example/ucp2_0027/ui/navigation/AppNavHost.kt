package com.example.ucp2_0027.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ucp2_0027.ui.screens.auth.LoginScreen
import com.example.ucp2_0027.ui.screens.auth.RegisterScreen
import com.example.ucp2_0027.ui.viewmodel.AuthCheckState
import com.example.ucp2_0027.ui.viewmodel.AuthViewModel

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModel.Factory.provide(context)
    )

    val authCheckState by authViewModel.authCheckState.collectAsState()
    val username by authViewModel.usernameFlow.collectAsState()
    val loginUiState by authViewModel.loginUiState.collectAsState()
    val registerUiState by authViewModel.registerUiState.collectAsState()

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
    var pendingRegistrationMessage by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(authCheckState) {
        val currentRoute = navController.currentBackStackEntry?.destination?.route
        when (authCheckState) {
            AuthCheckState.Authenticated -> {
                if (currentRoute == Screen.Login.route || currentRoute == Screen.Register.route) {
                    navController.navigate(Screen.Catalog.route) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
            AuthCheckState.Unauthenticated -> {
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
                registrationSuccessMessage = pendingRegistrationMessage,
                onConsumeRegistrationMessage = { pendingRegistrationMessage = null },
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
                    pendingRegistrationMessage = successMessage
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
            CatalogPlaceholderScreen(
                username = username,
                onNavigateToDetail = { hewanId ->
                    navController.navigate(Screen.Detail.createRoute(hewanId))
                },
                onNavigateToAddForm = {
                    navController.navigate(Screen.Form.createRoute())
                },
                onLogoutClick = {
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
            DetailPlaceholderScreen(
                hewanId = hewanId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEdit = { id ->
                    navController.navigate(Screen.Form.createRoute(id))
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
            FormPlaceholderScreen(
                hewanId = hewanId,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CatalogPlaceholderScreen(
    username: String?,
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToAddForm: () -> Unit,
    onLogoutClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Katalog TernakKU",
                        fontWeight = FontWeight.SemiBold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                actions = {
                    IconButton(onClick = onLogoutClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Logout,
                            contentDescription = "Logout"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToAddForm) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = "Tambah Hewan"
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Pets,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Selamat datang${if (!username.isNullOrBlank()) ", $username" else ""}!",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Sesi autentikasi JWT aktif. Halaman katalog hewan ternak akan diimplementasikan pada tahap berikutnya.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    OutlinedButton(
                        onClick = { onNavigateToDetail(1) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Preview Rute Detail (ID: 1)")
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = onLogoutClick,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Logout")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailPlaceholderScreen(
    hewanId: Int,
    onNavigateBack: () -> Unit,
    onNavigateToEdit: (Int) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Hewan #$hewanId") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Placeholder Detail Hewan (ID: $hewanId)",
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { onNavigateToEdit(hewanId) }) {
                Text("Buka Mode Edit")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FormPlaceholderScreen(
    hewanId: Int,
    onNavigateBack: () -> Unit
) {
    val isEditMode = hewanId != Screen.Form.DEFAULT_HEWAN_ID
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (isEditMode) "Edit Hewan #$hewanId" else "Tambah Hewan")
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (isEditMode) {
                    "Placeholder Form Edit Hewan (ID: $hewanId)"
                } else {
                    "Placeholder Form Tambah Hewan"
                },
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
        }
    }
}
