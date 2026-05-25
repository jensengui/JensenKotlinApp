package com.example.jensenkotlinapp.feature.login

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.jensenkotlinapp.core.logging.AppLog

@Composable
fun LoginRoute(
    onLoginSuccess: () -> Unit,
) {
    val viewModel: LoginViewModel = hiltViewModel()

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                LoginUiEffect.LoginSuccess -> {
                    AppLog.i("Login success effect received")
                    onLoginSuccess()
                }
            }
        }
    }

    LoginScreen(
        uiState = uiState,
        onAction = viewModel::onAction,
    )
}
