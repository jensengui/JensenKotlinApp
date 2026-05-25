package com.example.jensenkotlinapp.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.jensenkotlinapp.core.logging.AppLog
import com.example.jensenkotlinapp.core.navigation.AppRoute
import com.example.jensenkotlinapp.feature.content.detail.ContentDetailRoute
import com.example.jensenkotlinapp.feature.content.list.ContentListRoute
import com.example.jensenkotlinapp.feature.home.HomeRoute
import com.example.jensenkotlinapp.feature.login.LoginRoute
import kotlinx.coroutines.launch

@Composable
fun AppNavHost() {
    val viewModel: AppNavViewModel = hiltViewModel()
    val startState by viewModel.startState.collectAsStateWithLifecycle()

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
                startDestination = AppRoute.Home.route,
                viewModel = viewModel,
            )
        }

        is AppStartState.LoggedOut -> {
            AppNavHostContent(
                startDestination = AppRoute.Login.route,
                viewModel = viewModel,
            )
        }
    }
}

@Composable
private fun AppNavHostContent(
    startDestination: String,
    viewModel: AppNavViewModel,
) {
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()

    NavHost(
        navController = navController,
        startDestination = startDestination,
    ) {
        composable(AppRoute.Login.route) {
            LoginRoute(
                onLoginSuccess = {
                    viewModel.onLoginSuccess()
                    navController.navigate(AppRoute.Home.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
            )
        }

        composable(AppRoute.Home.route) {
            HomeRoute(
                onLogout = {
                    viewModel.onLogout()
                    navController.navigate(AppRoute.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onOpenContent = {
                    navController.navigate(AppRoute.ContentList.route)
                },
            )
        }

        composable(AppRoute.ContentList.route) {
            ContentListRoute(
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
        ) {
            ContentDetailRoute(
                onBack = { navController.popBackStack() },
            )
        }
    }
}
