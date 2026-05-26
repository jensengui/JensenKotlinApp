package com.example.jensenkotlinapp.core.security

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.jensenkotlinapp.core.model.AuthToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Sample [SecureTokenStorage] implementation backed by DataStore Preferences.
 *
 * **This is NOT production-grade secure storage.** Tokens are stored as
 * plaintext in DataStore Preferences. For production, replace with a
 * Keystore-backed encrypted storage implementation.
 *
 * Token validity: [observeToken] returns `null` unless all three fields
 * (accessToken, refreshToken, expiresAt) are present and non-blank.
 * [saveToken] with a blank accessToken or refreshToken triggers
 * [clearToken] instead of saving an invalid token.
 */
class DataStoreTokenStorage(
    private val dataStore: DataStore<Preferences>,
) : SecureTokenStorage {

    override fun observeToken(): Flow<AuthToken?> {
        return dataStore.data.map { prefs ->
            val accessToken = prefs[KEY_ACCESS_TOKEN]
            val refreshToken = prefs[KEY_REFRESH_TOKEN]
            val expiresAt = prefs[KEY_EXPIRES_AT]
            if (accessToken.isNullOrBlank() || refreshToken.isNullOrBlank() || expiresAt == null) {
                null
            } else {
                AuthToken(
                    accessToken = accessToken,
                    refreshToken = refreshToken,
                    expiresAtEpochMillis = expiresAt,
                )
            }
        }
    }

    override suspend fun saveToken(token: AuthToken) {
        if (token.accessToken.isBlank() || token.refreshToken.isBlank()) {
            clearToken()
            return
        }
        dataStore.edit { prefs ->
            prefs[KEY_ACCESS_TOKEN] = token.accessToken
            prefs[KEY_REFRESH_TOKEN] = token.refreshToken
            prefs[KEY_EXPIRES_AT] = token.expiresAtEpochMillis
        }
    }

    override suspend fun clearToken() {
        dataStore.edit { prefs ->
            prefs.remove(KEY_ACCESS_TOKEN)
            prefs.remove(KEY_REFRESH_TOKEN)
            prefs.remove(KEY_EXPIRES_AT)
        }
    }

    internal companion object {
        val KEY_ACCESS_TOKEN = stringPreferencesKey("token_access_token")
        val KEY_REFRESH_TOKEN = stringPreferencesKey("token_refresh_token")
        val KEY_EXPIRES_AT = longPreferencesKey("token_expires_at")
    }
}
