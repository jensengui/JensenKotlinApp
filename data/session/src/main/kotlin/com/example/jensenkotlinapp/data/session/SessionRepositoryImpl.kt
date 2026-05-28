package com.example.jensenkotlinapp.data.session

import com.example.jensenkotlinapp.core.model.AuthToken
import com.example.jensenkotlinapp.core.security.SecureTokenStorage
import com.example.jensenkotlinapp.domain.session.SessionRepository
import com.example.jensenkotlinapp.domain.session.SessionState
import com.example.jensenkotlinapp.domain.session.SessionStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SessionRepositoryImpl(
    private val tokenStorage: SecureTokenStorage,
    private val clock: () -> Long = { System.currentTimeMillis() },
) : SessionRepository {
    override fun observeSession(): Flow<SessionState> =
        tokenStorage.observeToken().map { token ->
            when {
                token == null ->
                    SessionState(
                        isLoggedIn = false,
                        hasValidToken = false,
                        status = SessionStatus.LoggedOut,
                    )
                token.expiresAtEpochMillis <= clock() ->
                    SessionState(
                        isLoggedIn = false,
                        hasValidToken = false,
                        status = SessionStatus.Expired,
                    )
                else ->
                    SessionState(
                        isLoggedIn = true,
                        hasValidToken = true,
                        status = SessionStatus.LoggedIn,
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
