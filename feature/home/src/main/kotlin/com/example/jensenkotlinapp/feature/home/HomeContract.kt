package com.example.jensenkotlinapp.feature.home

data class HomeUiState(
    val title: String = "Jensen Kotlin App",
    val description: String = "中大型 Android 架构样板工程",
)

sealed class HomeUiAction {
    object LogoutClicked : HomeUiAction()

    object OpenContentClicked : HomeUiAction()
}

sealed class HomeUiEffect {
    object Logout : HomeUiEffect()

    object OpenContent : HomeUiEffect()
}
