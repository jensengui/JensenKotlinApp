package com.example.jensenkotlinapp.domain.session

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class MarkLoggedInUseCaseTest {

    private lateinit var repository: FakeSessionRepository
    private lateinit var useCase: MarkLoggedInUseCase

    @Before
    fun setUp() {
        repository = FakeSessionRepository()
        useCase = MarkLoggedInUseCase(repository)
    }

    @Test
    fun `invoke marks session as logged in`() = runTest {
        useCase()
        assertTrue(repository.observeSession().first().isLoggedIn)
    }
}
