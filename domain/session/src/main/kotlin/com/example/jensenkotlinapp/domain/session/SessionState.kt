package com.example.jensenkotlinapp.domain.session

data class SessionState(
    val isLoggedIn: Boolean,
    val hasValidToken: Boolean = false,
)
