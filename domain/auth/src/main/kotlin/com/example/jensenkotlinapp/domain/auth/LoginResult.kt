package com.example.jensenkotlinapp.domain.auth

import com.example.jensenkotlinapp.core.model.AuthToken

data class LoginResult(
    val userId: String,
    val displayName: String,
    val token: AuthToken,
)
