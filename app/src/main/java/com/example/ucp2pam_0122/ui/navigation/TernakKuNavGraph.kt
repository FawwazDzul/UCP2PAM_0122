package com.example.ucp2pam_0122.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ucp2pam_0122.AppContainer
import com.example.ucp2pam_0122.ui.auth.AuthViewModel
import com.example.ucp2pam_0122.ui.auth.LoginScreen
import com.example.ucp2pam_0122.ui.auth.RegisterScreen
import com.example.ucp2pam_0122.ui.components.FullScreenLoading
import com.example.ucp2pam_0122.ui.hewan.HewanDetailScreen
import com.example.ucp2pam_0122.ui.hewan.HewanFormScreen
import com.example.ucp2pam_0122.ui.hewan.HewanViewModel
import com.example.ucp2pam_0122.ui.hewan.HomeScreen

@Composable
fun TernakKuNavGraph(
    appContainer: AppContainer
) {
    val navController = rememberNavController()

    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModel.provideFactory(appContainer.authRepository)
    )
    val hewanViewModel: HewanViewModel = viewModel(
        factory = HewanViewModel.provideFactory(appContainer.hewanRepository)
    )

    val authState by authViewModel.uiState.collectAsStateWithLifecycle()
    val hewanState by hewanViewModel.uiState.collectAsStateWithLifecycle()

    // Dengarkan event 401/403 global dari OkHttp AuthInterceptor
    LaunchedEffect(Unit) {
        appContainer.unauthorizedEvents.collect {
            hewanViewModel.resetState()
            authViewModel.handleUnauthorized()
        }
    }

    // Dengarkan error unauthorized dari operasi HewanViewModel
    LaunchedEffect(hewanState.unauthorizedError) {
        val msg = hewanState.unauthorizedError
        if (msg != null) {
            hewanViewModel.consumeUnauthorizedError()
            hewanViewModel.resetState()
            authViewModel.handleUnauthorized(msg)
        }
    }

    if (authState.isCheckingSession) {
        FullScreenLoading(message = "Memeriksa sesi autentikasi...")
        return
    }

    // Sinkronisasi route berdasarkan status autentikasi JWT
    LaunchedEffect(authState.isLoggedIn) {
        val currentRoute = navController.currentBackStackEntry?.destination?.route
        if (authState.isLoggedIn) {
            hewanViewModel.loadHewanList()
            if (currentRoute == Screen.Login.route || currentRoute == Screen.Register.route) {
                navController.navigate(Screen.Home.route) {
                    popUpTo(Screen.Login.route) { inclusive = true }
                    launchSingleTop = true
                }
            }
        } else {
            hewanViewModel.resetState()
            if (currentRoute != null &&
                currentRoute != Screen.Login.route &&
                currentRoute != Screen.Register.route
            ) {
                navController.navigate(Screen.Login.route) {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
    }

    val startDestination = if (authState.isLoggedIn) Screen.Home.route else Screen.Login.route

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                uiState = authState,
                onLoginClick = { email, password ->
                    authViewModel.login(email, password)
                },
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                },
                onClearMessages = { authViewModel.clearMessages() }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                uiState = authState,
                onRegisterClick = { username, email, password, confirmPassword ->
                    authViewModel.register(username, email, password, confirmPassword)
                },
                onNavigateBackToLogin = {
                    navController.popBackStack()
                },
                onConsumeRegisterSuccess = { authViewModel.consumeRegisterSuccess() },
                onClearMessages = { authViewModel.clearMessages() }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                username = authState.session.username,
                uiState = hewanState,
                onSearchQueryChange = { hewanViewModel.onSearchQueryChange(it) },
                onStatusFilterChange = { hewanViewModel.onStatusFilterChange(it) },
                onRefresh = { hewanViewModel.loadHewanList() },
                onHewanClick = { id ->
                    hewanViewModel.clearMessages()
                    navController.navigate(Screen.Detail.createRoute(id))
                },
                onAddClick = {
                    hewanViewModel.clearMessages()
                    hewanViewModel.clearSelectedHewan()
                    navController.navigate(Screen.AddHewan.route)
                },
                onLogoutClick = {
                    hewanViewModel.resetState()
                    authViewModel.logout()
                },
                onClearMessages = { hewanViewModel.clearMessages() }
            )
        }

        composable(
            route = Screen.Detail.route,
            arguments = listOf(navArgument(Screen.Detail.ARG_HEWAN_ID) { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt(Screen.Detail.ARG_HEWAN_ID) ?: return@composable
            HewanDetailScreen(
                hewanId = hewanId,
                uiState = hewanState,
                onLoadDetail = { hewanViewModel.loadHewanDetail(it) },
                onBackClick = { navController.popBackStack() },
                onEditClick = { id ->
                    hewanViewModel.clearMessages()
                    navController.navigate(Screen.EditHewan.createRoute(id))
                },
                onDeleteConfirm = { id -> hewanViewModel.deleteHewan(id) },
                onDeleteCompleted = {
                    hewanViewModel.consumeOperationCompleted()
                    navController.popBackStack()
                },
                onClearMessages = { hewanViewModel.clearMessages() }
            )
        }

        composable(Screen.AddHewan.route) {
            HewanFormScreen(
                hewanId = null,
                uiState = hewanState,
                onLoadDetail = {},
                onSubmitCreate = { nama, jenis, harga, tanggalLahir, status ->
                    hewanViewModel.createHewan(nama, jenis, harga, tanggalLahir, status)
                },
                onSubmitUpdate = { _, _, _, _, _, _ -> },
                onBackClick = { navController.popBackStack() },
                onOperationCompleted = {
                    hewanViewModel.consumeOperationCompleted()
                    navController.popBackStack()
                },
                onClearMessages = { hewanViewModel.clearMessages() }
            )
        }

        composable(
            route = Screen.EditHewan.route,
            arguments = listOf(navArgument(Screen.EditHewan.ARG_HEWAN_ID) { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt(Screen.EditHewan.ARG_HEWAN_ID) ?: return@composable
            HewanFormScreen(
                hewanId = hewanId,
                uiState = hewanState,
                onLoadDetail = { hewanViewModel.loadHewanDetail(it) },
                onSubmitCreate = { _, _, _, _, _ -> },
                onSubmitUpdate = { id, nama, jenis, harga, tanggalLahir, status ->
                    hewanViewModel.updateHewan(id, nama, jenis, harga, tanggalLahir, status)
                },
                onBackClick = { navController.popBackStack() },
                onOperationCompleted = {
                    hewanViewModel.consumeOperationCompleted()
                    navController.popBackStack()
                },
                onClearMessages = { hewanViewModel.clearMessages() }
            )
        }
    }
}
