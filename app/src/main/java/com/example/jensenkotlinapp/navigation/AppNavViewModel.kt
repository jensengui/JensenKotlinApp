package com.example.jensenkotlinapp.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jensenkotlinapp.core.logging.AppLog
import com.example.jensenkotlinapp.domain.session.ClearSessionUseCase
import com.example.jensenkotlinapp.domain.session.ObserveSessionUseCase
import com.example.jensenkotlinapp.domain.session.SessionStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 应用级导航 ViewModel，负责 session → AppStartState 的映射。
 *
 * 通过 [ObserveSessionUseCase] 订阅会话状态，将 [SessionStatus] 映射为
 * [AppStartState]（LoggedIn / LoggedOut / SessionExpired / Loading）。
 * [onLogout] 清除会话并触发状态重映射。
 *
 * **边界**：此 ViewModel 不持有 NavController / Context / Activity 引用。
 * 导航跳转由 [AppNavHost] 根据 [startState] 决定，ViewModel 只提供状态。
 */
@HiltViewModel
class AppNavViewModel
    @Inject
    constructor(
        private val observeSessionUseCase: ObserveSessionUseCase,
        private val clearSessionUseCase: ClearSessionUseCase,
    ) : ViewModel() {
        val startState: StateFlow<AppStartState> =
            observeSessionUseCase()
                .map { session ->
                    when (session.status) {
                        SessionStatus.LoggedIn -> AppStartState.LoggedIn
                        SessionStatus.LoggedOut -> AppStartState.LoggedOut
                        SessionStatus.Expired -> AppStartState.SessionExpired
                    }
                }.stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5_000),
                    initialValue = AppStartState.Loading,
                )

        fun onLogout() {
            viewModelScope.launch {
                clearSessionUseCase()
                AppLog.i("User logged out — session cleared")
            }
        }
    }
