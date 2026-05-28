package com.example.jensenkotlinapp.domain.session

enum class SessionStatus {
    LoggedOut,
    LoggedIn,
    Expired,
}

data class SessionState(
    val isLoggedIn: Boolean,
    val hasValidToken: Boolean = false,
    val status: SessionStatus = SessionStatus.LoggedOut,
)
