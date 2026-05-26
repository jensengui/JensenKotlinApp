package com.example.jensenkotlinapp.data.session

import com.example.jensenkotlinapp.core.model.AuthToken
import com.example.jensenkotlinapp.core.security.SecureTokenStorage
import com.example.jensenkotlinapp.domain.session.SessionRepository
import com.example.jensenkotlinapp.domain.session.SessionState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SessionRepositoryImpl(
    private val tokenStorage: SecureTokenStorage,
    private val clock: () -> Long = { System.currentTimeMillis() },
) : SessionRepository {

    override fun observeSession(): Flow<SessionState> {
        return tokenStorage.observeToken().map { token ->
            val isValid = token != null && token.expiresAtEpochMillis > clock()
            SessionState(
                isLoggedIn = isValid,
                hasValidToken = isValid,
            )
        }
    }

    override suspend fun markLoggedIn(token: AuthToken) {
        tokenStorage.saveToken(token)
    }

    override suspend fun clearSession() {
        tokenStorage.clearToken()
    }
}
