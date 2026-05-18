package com.example.jensenkotlinapp.domain.session

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ObserveSessionUseCaseTest {

    private lateinit var repository: FakeSessionRepository
    private lateinit var useCase: ObserveSessionUseCase

    @Before
    fun setUp() {
        repository = FakeSessionRepository()
        useCase = ObserveSessionUseCase(repository)
    }

    @Test
    fun `initial state is not logged in`() = runTest {
        val result = useCase().first()
        assertFalse(result.isLoggedIn)
    }

    @Test
    fun `emits logged in after markLoggedIn`() = runTest {
        repository.markLoggedIn()
        val result = useCase().first()
        assertTrue(result.isLoggedIn)
    }

    @Test
    fun `emits logged out after clearSession`() = runTest {
        repository.markLoggedIn()
        repository.clearSession()
        val result = useCase().first()
        assertFalse(result.isLoggedIn)
    }
}
