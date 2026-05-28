package com.example.jensenkotlinapp.feature.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jensenkotlinapp.core.common.AppError
import com.example.jensenkotlinapp.core.common.AppResult
import com.example.jensenkotlinapp.core.common.ErrorMessageMapper
import com.example.jensenkotlinapp.core.logging.AppLog
import com.example.jensenkotlinapp.domain.auth.LoginUseCase
import com.example.jensenkotlinapp.domain.session.MarkLoggedInUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel
    @Inject
    constructor(
        private val loginUseCase: LoginUseCase,
        private val markLoggedInUseCase: MarkLoggedInUseCase,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(LoginUiState())
        val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

        private val _effect = Channel<LoginUiEffect>(Channel.BUFFERED)
        val effect: Flow<LoginUiEffect> = _effect.receiveAsFlow()

        fun onAction(action: LoginUiAction) {
            when (action) {
                is LoginUiAction.PhoneNumberChanged -> {
                    _uiState.update {
                        it.copy(phoneNumber = action.value, phoneNumberError = null, loginError = null)
                    }
                }

                is LoginUiAction.PasswordChanged -> {
                    _uiState.update {
                        it.copy(password = action.value, passwordError = null, loginError = null)
                    }
                }

                is LoginUiAction.LoginClicked -> login()
            }
        }

        private fun login() {
            val state = _uiState.value
            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true, loginError = null) }

                when (val result = loginUseCase(state.phoneNumber, state.password)) {
                    is AppResult.Success -> {
                        markLoggedInUseCase(result.data.token)
                        AppLog.i("Login succeeded")
                        _effect.send(LoginUiEffect.LoginSuccess)
                    }

                    is AppResult.Error -> {
                        handleError(result.error)
                    }
                }

                _uiState.update { it.copy(isLoading = false) }
            }
        }

        private suspend fun handleError(error: AppError) {
            when (error) {
                is AppError.Validation -> {
                    val userMessage = ErrorMessageMapper.toUserMessage(error)
                    _uiState.update {
                        when (error.field) {
                            "phoneNumber" -> it.copy(phoneNumberError = userMessage)
                            "password" -> it.copy(passwordError = userMessage)
                            else -> it.copy(loginError = userMessage)
                        }
                    }
                }

                else -> {
                    _uiState.update { it.copy(loginError = ErrorMessageMapper.toUserMessage(error)) }
                }
            }
        }
    }
