package com.example.jensenkotlinapp.feature.login

import com.example.jensenkotlinapp.core.common.AppError
import com.example.jensenkotlinapp.core.common.AppResult
import com.example.jensenkotlinapp.core.model.AuthToken
import com.example.jensenkotlinapp.domain.auth.AuthRepository
import com.example.jensenkotlinapp.domain.auth.LoginResult
import com.example.jensenkotlinapp.domain.auth.LoginUseCase
import com.example.jensenkotlinapp.domain.session.MarkLoggedInUseCase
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
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {
    private val testDispatcher = StandardTestDispatcher()

    private val sampleToken = AuthToken("sample-access", "sample-refresh", 2000000000000L)
    private val sampleLoginResult = LoginResult("user_001", "Test", sampleToken)

    private val successRepo =
        object : AuthRepository {
            override suspend fun login(
                phoneNumber: String,
                password: String,
            ): AppResult<LoginResult> = AppResult.Success(sampleLoginResult)

            override suspend fun refreshToken(refreshToken: String): AppResult<AuthToken> =
                AppResult.Error(AppError.Unauthorized())
        }

    private val errorRepo =
        object : AuthRepository {
            override suspend fun login(
                phoneNumber: String,
                password: String,
            ): AppResult<LoginResult> = AppResult.Error(AppError.Business("手机号或密码错误"))

            override suspend fun refreshToken(refreshToken: String): AppResult<AuthToken> =
                AppResult.Error(AppError.Unauthorized())
        }

    private class FakeSessionRepository : SessionRepository {
        private val session = MutableStateFlow(SessionState(isLoggedIn = false))
        var lastSavedToken: AuthToken? = null

        override fun observeSession(): Flow<SessionState> = session

        override suspend fun markLoggedIn(token: AuthToken) {
            lastSavedToken = token
            session.value = SessionState(isLoggedIn = true, hasValidToken = true, status = SessionStatus.LoggedIn)
        }

        override suspend fun clearSession() {
            lastSavedToken = null
            session.value = SessionState(isLoggedIn = false, hasValidToken = false, status = SessionStatus.LoggedOut)
        }
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(authRepo: AuthRepository = successRepo): Pair<LoginViewModel, FakeSessionRepository> {
        val sessionRepo = FakeSessionRepository()
        val vm =
            LoginViewModel(
                loginUseCase = LoginUseCase(authRepo),
                markLoggedInUseCase = MarkLoggedInUseCase(sessionRepo),
            )
        return vm to sessionRepo
    }

    @Test
    fun `initial state is correct`() {
        val (vm, _) = createViewModel()
        assertEquals(LoginUiState(), vm.uiState.value)
    }

    @Test
    fun `phoneNumberChanged updates state and clears errors`() =
        runTest {
            val (vm, _) = createViewModel()
            vm.onAction(LoginUiAction.PhoneNumberChanged("138"))
            assertEquals("138", vm.uiState.value.phoneNumber)
            assertNull(vm.uiState.value.phoneNumberError)
            assertNull(vm.uiState.value.loginError)
        }

    @Test
    fun `passwordChanged updates state and clears errors`() =
        runTest {
            val (vm, _) = createViewModel()
            vm.onAction(LoginUiAction.PasswordChanged("abc"))
            assertEquals("abc", vm.uiState.value.password)
            assertNull(vm.uiState.value.passwordError)
            assertNull(vm.uiState.value.loginError)
        }

    @Test
    fun `login with empty fields sets validation errors`() =
        runTest {
            val (vm, _) = createViewModel()
            vm.onAction(LoginUiAction.LoginClicked)
            advanceUntilIdle()
            assertFalse(vm.uiState.value.isLoading)
            assertNotNull(vm.uiState.value.phoneNumberError)
        }

    @Test
    fun `login with valid credentials emits LoginSuccess`() =
        runTest {
            val (vm, sessionRepo) = createViewModel()
            vm.onAction(LoginUiAction.PhoneNumberChanged("13800138000"))
            vm.onAction(LoginUiAction.PasswordChanged("123456"))
            vm.onAction(LoginUiAction.LoginClicked)
            advanceUntilIdle()
            val effect = vm.effect.first()
            assertTrue(effect is LoginUiEffect.LoginSuccess)
            assertEquals(sampleToken, sessionRepo.lastSavedToken)
            assertFalse(vm.uiState.value.isLoading)
        }

    @Test
    fun `login with wrong credentials sets loginError and does not save token`() =
        runTest {
            val (vm, sessionRepo) = createViewModel(errorRepo)
            vm.onAction(LoginUiAction.PhoneNumberChanged("13800138000"))
            vm.onAction(LoginUiAction.PasswordChanged("123456"))
            vm.onAction(LoginUiAction.LoginClicked)
            advanceUntilIdle()
            assertFalse(vm.uiState.value.isLoading)
            assertNotNull(vm.uiState.value.loginError)
            assertNull(sessionRepo.lastSavedToken)
        }
}
