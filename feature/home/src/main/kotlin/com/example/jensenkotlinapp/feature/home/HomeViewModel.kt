package com.example.jensenkotlinapp.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jensenkotlinapp.core.logging.AppLog
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel
    @Inject
    constructor() : ViewModel() {
        private val _uiState = MutableStateFlow(HomeUiState())
        val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

        private val _effect = Channel<HomeUiEffect>(Channel.BUFFERED)
        val effect: Flow<HomeUiEffect> = _effect.receiveAsFlow()

        fun onAction(action: HomeUiAction) {
            when (action) {
                is HomeUiAction.LogoutClicked -> logout()
                is HomeUiAction.OpenContentClicked -> openContent()
            }
        }

        private fun logout() {
            viewModelScope.launch {
                AppLog.i("User requested logout")
                _effect.send(HomeUiEffect.Logout)
            }
        }

        private fun openContent() {
            viewModelScope.launch {
                AppLog.i("User requested open content list")
                _effect.send(HomeUiEffect.OpenContent)
            }
        }
    }
