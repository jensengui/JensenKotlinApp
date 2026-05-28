package com.example.jensenkotlinapp.navigation

import com.example.jensenkotlinapp.core.model.AuthToken
import com.example.jensenkotlinapp.domain.session.ClearSessionUseCase
import com.example.jensenkotlinapp.domain.session.ObserveSessionUseCase
import com.example.jensenkotlinapp.domain.session.SessionRepository
import com.example.jensenkotlinapp.domain.session.SessionState
import com.example.jensenkotlinapp.domain.session.SessionStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AppNavViewModelTest {
    private val testDispatcher = StandardTestDispatcher()
    private lateinit var sessionRepository: InMemorySessionRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        sessionRepository = InMemorySessionRepository()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial startState is Loading`() =
        runTest {
            val viewModel = createViewModel()
            assertTrue(viewModel.startState.value is AppStartState.Loading)
        }

    @Test
    fun `logged in session produces LoggedIn startState`() =
        runTest {
            sessionRepository.setLoggedIn(true)
            val viewModel = createViewModel()
            val state = viewModel.startState.first { it !is AppStartState.Loading }
            assertTrue(state is AppStartState.LoggedIn)
        }

    @Test
    fun `onLogout calls clearSession`() =
        runTest {
            sessionRepository.setLoggedIn(true)
            val viewModel = createViewModel()
            viewModel.onLogout()
            advanceUntilIdle()
            assertTrue(!sessionRepository.isLoggedIn)
        }

    @Test
    fun `onLogout from logged in resets to logged out`() =
        runTest {
            sessionRepository.setLoggedIn(true)
            val viewModel = createViewModel()
            viewModel.onLogout()
            advanceUntilIdle()
            assertTrue(!sessionRepository.isLoggedIn)
        }

    @Test
    fun `expired session produces SessionExpired startState`() =
        runTest {
            sessionRepository.setExpired()
            val viewModel = createViewModel()
            val state = viewModel.startState.first { it !is AppStartState.Loading }
            assertTrue(state is AppStartState.SessionExpired)
        }

    private fun createViewModel(): AppNavViewModel =
        AppNavViewModel(
            observeSessionUseCase = ObserveSessionUseCase(sessionRepository),
            clearSessionUseCase = ClearSessionUseCase(sessionRepository),
        )

    private class InMemorySessionRepository : SessionRepository {
        private val session = MutableStateFlow(SessionState(isLoggedIn = false))
        val isLoggedIn: Boolean get() = session.value.isLoggedIn

        fun setLoggedIn(value: Boolean) {
            session.value =
                SessionState(
                    isLoggedIn = value,
                    hasValidToken = value,
                    status = if (value) SessionStatus.LoggedIn else SessionStatus.LoggedOut,
                )
        }

        fun setExpired() {
            session.value =
                SessionState(
                    isLoggedIn = false,
                    hasValidToken = false,
                    status = SessionStatus.Expired,
                )
        }

        override fun observeSession(): Flow<SessionState> = session

        override suspend fun markLoggedIn(token: AuthToken) {
            session.value =
                SessionState(
                    isLoggedIn = true,
                    hasValidToken = true,
                    status = SessionStatus.LoggedIn,
                )
        }

        override suspend fun clearSession() {
            session.value =
                SessionState(
                    isLoggedIn = false,
                    hasValidToken = false,
                    status = SessionStatus.LoggedOut,
                )
        }
    }
}
