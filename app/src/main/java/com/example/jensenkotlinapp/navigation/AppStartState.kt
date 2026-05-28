package com.example.jensenkotlinapp.navigation

sealed interface AppStartState {
    data object Loading : AppStartState

    data object LoggedIn : AppStartState

    data object LoggedOut : AppStartState

    data object SessionExpired : AppStartState
}
