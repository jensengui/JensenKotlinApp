package com.example.jensenkotlinapp.core.security

import com.example.jensenkotlinapp.core.model.AuthToken
import kotlinx.coroutines.flow.Flow

/**
 * Abstraction for storing and retrieving authentication tokens.
 *
 * **Important**: The default [DataStoreTokenStorage] implementation stores
 * tokens in plaintext in DataStore Preferences and is NOT suitable for
 * production use. It is a sample implementation for establishing the
 * token/session architecture. Production deployments should replace it
 * with a Keystore-backed encrypted storage implementation.
 */
interface SecureTokenStorage {
    fun observeToken(): Flow<AuthToken?>

    suspend fun saveToken(token: AuthToken)

    suspend fun clearToken()
}
