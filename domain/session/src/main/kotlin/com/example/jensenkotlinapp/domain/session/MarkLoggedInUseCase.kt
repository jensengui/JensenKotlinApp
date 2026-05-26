package com.example.jensenkotlinapp.domain.session

import com.example.jensenkotlinapp.core.model.AuthToken

class MarkLoggedInUseCase(
    private val repository: SessionRepository,
) {
    suspend operator fun invoke(token: AuthToken) {
        repository.markLoggedIn(token)
    }
}
