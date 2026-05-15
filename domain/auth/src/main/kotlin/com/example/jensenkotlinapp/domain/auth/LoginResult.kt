package com.example.jensenkotlinapp.domain.auth

/**
 * The result of a successful login.
 *
 * @property userId Unique identifier for the authenticated user.
 * @property displayName Human-readable name shown in the UI.
 */
data class LoginResult(
    val userId: String,
    val displayName: String,
)
