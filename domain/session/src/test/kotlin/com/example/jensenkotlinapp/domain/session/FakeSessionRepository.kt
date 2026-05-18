package com.example.jensenkotlinapp.domain.session

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

internal class FakeSessionRepository : SessionRepository {

    private val _session = MutableStateFlow(SessionState(isLoggedIn = false))

    override fun observeSession(): Flow<SessionState> = _session

    override suspend fun markLoggedIn() {
        _session.value = SessionState(isLoggedIn = true)
    }

    override suspend fun clearSession() {
        _session.value = SessionState(isLoggedIn = false)
    }
}
