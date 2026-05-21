package com.example.jensenkotlinapp.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.jensenkotlinapp.JensenKotlinApp.AppContainer
import com.example.jensenkotlinapp.core.logging.AppLog
import com.example.jensenkotlinapp.core.navigation.AppRoute
import com.example.jensenkotlinapp.feature.content.detail.ContentDetailRoute
import com.example.jensenkotlinapp.feature.content.list.ContentListRoute
import com.example.jensenkotlinapp.feature.home.HomeRoute
import com.example.jensenkotlinapp.feature.login.LoginRoute
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@Composable
fun AppNavHost(appContainer: AppContainer) {
    val startFlow = remember {
        appContainer.observeSessionUseCase()
            .map { session ->
                if (session.isLoggedIn) AppStartState.LoggedIn else AppStartState.LoggedOut
            }
    }
    val startState by startFlow.collectAsState(initial = AppStartState.Loading)

    when (startState) {
        AppStartState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        }

        is AppStartState.LoggedIn -> {
            AppNavHostContent(
                appContainer = appContainer,
                startDestination = AppRoute.Home.route,
            )
        }

        is AppStartState.LoggedOut -> {
            AppNavHostContent(
                appContainer = appContainer,
                startDestination = AppRoute.Login.route,
            )
        }
    }
}

@Composable
private fun AppNavHostContent(
    appContainer: AppContainer,
    startDestination: String,
) {
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()

    val startDestination = AppRoute.Login.route

    NavHost(
        navController = navController,
        startDestination = startDestination,
    ) {
        composable(AppRoute.Login.route) {
            LoginRoute(
                loginUseCase = appContainer.loginUseCase,
                onLoginSuccess = {
                    scope.launch {
                        appContainer.markLoggedInUseCase()
                        AppLog.i("Login success — session persisted, navigating to Home")
                    }
                },
            )
        }

        composable(AppRoute.Home.route) {
            HomeRoute(
                onLogout = {
                    scope.launch {
                        appContainer.clearSessionUseCase()
                        AppLog.i("User logged out — session cleared, navigating to Login")
                        navController.navigate(AppRoute.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                },
                onOpenContent = {
                    navController.navigate(AppRoute.ContentList.route)
                },
            )
        }

        composable(AppRoute.ContentList.route) {
            ContentListRoute(
                getContentListUseCase = appContainer.getContentListUseCase,
                onContentClicked = { contentId ->
                    navController.navigate(AppRoute.ContentDetail.createRoute(contentId))
                },
                onBack = { navController.popBackStack() },
            )
        }

        composable(
            route = AppRoute.ContentDetail.route,
            arguments = listOf(
                navArgument(AppRoute.ContentDetail.ARG_CONTENT_ID) { type = NavType.StringType },
            ),
        ) { backStackEntry ->
            val contentId = backStackEntry.arguments
                ?.getString(AppRoute.ContentDetail.ARG_CONTENT_ID).orEmpty()
            ContentDetailRoute(
                contentId = contentId,
                getContentDetailUseCase = appContainer.getContentDetailUseCase,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
