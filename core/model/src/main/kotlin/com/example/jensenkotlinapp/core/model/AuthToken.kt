package com.example.jensenkotlinapp.core.model

data class AuthToken(
    val accessToken: String,
    val refreshToken: String,
    val expiresAtEpochMillis: Long,
)
