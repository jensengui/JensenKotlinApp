package com.example.jensenkotlinapp.domain.session

import com.example.jensenkotlinapp.core.model.AuthToken
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test

class ClearSessionUseCaseTest {
    private lateinit var repository: FakeSessionRepository
    private lateinit var useCase: ClearSessionUseCase

    @Before
    fun setUp() {
        repository = FakeSessionRepository()
        useCase = ClearSessionUseCase(repository)
    }

    @Test
    fun `invoke clears session`() =
        runTest {
            repository.markLoggedIn(AuthToken("access", "refresh", 2000000000000L))
            useCase()
            assertFalse(repository.observeSession().first().isLoggedIn)
        }
}
