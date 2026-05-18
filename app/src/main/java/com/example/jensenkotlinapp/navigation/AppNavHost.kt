package com.example.jensenkotlinapp.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.jensenkotlinapp.JensenKotlinApp.AppContainer
import com.example.jensenkotlinapp.core.logging.AppLog
import com.example.jensenkotlinapp.core.navigation.AppRoute
import com.example.jensenkotlinapp.feature.home.HomeRoute
import com.example.jensenkotlinapp.feature.login.LoginRoute

@Composable
fun AppNavHost(appContainer: AppContainer) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppRoute.Login.route,
    ) {
        composable(AppRoute.Login.route) {
            LoginRoute(
                loginUseCase = appContainer.loginUseCase,
                onLoginSuccess = {
                    appContainer.sessionManager.markLoggedIn()
                    AppLog.i("Login success — navigating to Home")
                    navController.navigate(AppRoute.Home.route) {
                        popUpTo(AppRoute.Login.route) { inclusive = true }
                    }
                },
            )
        }

        composable(AppRoute.Home.route) {
            HomeRoute(
                onLogout = {
                    appContainer.sessionManager.clearSession()
                    AppLog.i("User logged out — navigating to Login")
                    navController.navigate(AppRoute.Login.route) {
                        popUpTo(AppRoute.Home.route) { inclusive = true }
                    }
                },
            )
        }
    }
}
