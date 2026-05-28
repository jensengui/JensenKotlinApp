package com.example.jensenkotlinapp.domain.auth

import com.example.jensenkotlinapp.core.common.AppResult
import com.example.jensenkotlinapp.core.model.AuthToken

/**
 * Repository interface for authentication operations.
 *
 * Implementations handle the actual authentication logic, whether
 * against a remote API or a local fake for development/testing.
 */
interface AuthRepository {
    suspend fun login(
        phoneNumber: String,
        password: String,
    ): AppResult<LoginResult>

    suspend fun refreshToken(refreshToken: String): AppResult<AuthToken>
}
