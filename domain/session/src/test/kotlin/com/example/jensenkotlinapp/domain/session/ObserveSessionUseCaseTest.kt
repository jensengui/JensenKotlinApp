package com.example.jensenkotlinapp.domain.session

import com.example.jensenkotlinapp.core.model.AuthToken
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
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
    fun `initial state is not logged in`() =
        runTest {
            val result = useCase().first()
            assertFalse(result.isLoggedIn)
        }

    @Test
    fun `emits logged in after markLoggedIn`() =
        runTest {
            repository.markLoggedIn(AuthToken("access", "refresh", 2000000000000L))
            val result = useCase().first()
            assertTrue(result.isLoggedIn)
        }

    @Test
    fun `emits logged out after clearSession`() =
        runTest {
            repository.markLoggedIn(AuthToken("access", "refresh", 2000000000000L))
            repository.clearSession()
            val result = useCase().first()
            assertFalse(result.isLoggedIn)
        }
}
