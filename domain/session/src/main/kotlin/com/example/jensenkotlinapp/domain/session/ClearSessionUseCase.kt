package com.example.jensenkotlinapp.domain.session

class ClearSessionUseCase(
    private val repository: SessionRepository,
) {
    suspend operator fun invoke() {
        repository.clearSession()
    }
}
