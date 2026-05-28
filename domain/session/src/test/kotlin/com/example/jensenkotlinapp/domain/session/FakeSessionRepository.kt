package com.example.jensenkotlinapp.domain.session

import com.example.jensenkotlinapp.core.model.AuthToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

internal class FakeSessionRepository : SessionRepository {
    private val session = MutableStateFlow(SessionState(isLoggedIn = false))

    override fun observeSession(): Flow<SessionState> = session

    override suspend fun markLoggedIn(token: AuthToken) {
        session.value = SessionState(isLoggedIn = true, hasValidToken = true, status = SessionStatus.LoggedIn)
    }

    override suspend fun clearSession() {
        session.value = SessionState(isLoggedIn = false, hasValidToken = false, status = SessionStatus.LoggedOut)
    }
}
