package com.example.jensenkotlinapp.feature.login

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.jensenkotlinapp.core.logging.AppLog
import com.example.jensenkotlinapp.domain.auth.LoginUseCase

/**
 * Entry-point composable for the login feature.
 *
 * Creates the [LoginViewModel] from the provided [LoginUseCase] and wires
 * it to the stateless [LoginScreen]. One-time effects such as successful
 * login are forwarded through the [onLoginSuccess] callback.
 *
 * @param loginUseCase The use case to authenticate the user.
 * @param onLoginSuccess Called when the user successfully logs in.
 */
@Composable
fun LoginRoute(
    loginUseCase: LoginUseCase,
    onLoginSuccess: () -> Unit,
) {
    val viewModel: LoginViewModel = viewModel(
        factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(
                modelClass: Class<T>,
            ): T = LoginViewModel(loginUseCase) as T
        },
    )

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
