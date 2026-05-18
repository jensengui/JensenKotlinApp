package com.example.jensenkotlinapp.domain.session

class MarkLoggedInUseCase(
    private val repository: SessionRepository,
) {
    suspend operator fun invoke() {
        repository.markLoggedIn()
    }
}
