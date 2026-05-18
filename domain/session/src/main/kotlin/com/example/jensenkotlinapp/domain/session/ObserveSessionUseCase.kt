package com.example.jensenkotlinapp.domain.session

import kotlinx.coroutines.flow.Flow

class ObserveSessionUseCase(
    private val repository: SessionRepository,
) {
    operator fun invoke(): Flow<SessionState> = repository.observeSession()
}
