package com.example.jensenkotlinapp.domain.session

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
    fun `invoke clears session`() = runTest {
        repository.markLoggedIn()
        useCase()
        assertFalse(repository.observeSession().first().isLoggedIn)
    }
}
