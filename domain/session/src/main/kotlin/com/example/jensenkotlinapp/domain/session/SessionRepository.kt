package com.example.jensenkotlinapp.domain.session

import kotlinx.coroutines.flow.Flow

interface SessionRepository {
    fun observeSession(): Flow<SessionState>
    suspend fun markLoggedIn()
    suspend fun clearSession()
}
