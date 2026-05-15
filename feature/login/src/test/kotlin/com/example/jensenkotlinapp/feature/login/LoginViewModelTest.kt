package com.example.jensenkotlinapp.feature.login

import com.example.jensenkotlinapp.core.common.AppError
import com.example.jensenkotlinapp.core.common.AppResult
import com.example.jensenkotlinapp.domain.auth.AuthRepository
import com.example.jensenkotlinapp.domain.auth.LoginResult
import com.example.jensenkotlinapp.domain.auth.LoginUseCase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val successUseCase = LoginUseCase(
        object : AuthRepository {
            override suspend fun login(
                phoneNumber: String,
                password: String,
            ): AppResult<LoginResult> =
                AppResult.Success(LoginResult("user_001", "Test"))
        },
    )

    private val errorUseCase = LoginUseCase(
        object : AuthRepository {
            override suspend fun login(
                phoneNumber: String,
                password: String,
            ): AppResult<LoginResult> =
                AppResult.Error(AppError.Business("手机号或密码错误"))
        },
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is correct`() {
        val viewModel = LoginViewModel(successUseCase)
        assertEquals(LoginUiState(), viewModel.uiState.value)
    }

    @Test
    fun `phoneNumberChanged updates state and clears errors`() = runTest {
        val viewModel = LoginViewModel(successUseCase)
        viewModel.onAction(LoginUiAction.PhoneNumberChanged("138"))
        assertEquals("138", viewModel.uiState.value.phoneNumber)
        assertNull(viewModel.uiState.value.phoneNumberError)
        assertNull(viewModel.uiState.value.loginError)
    }

    @Test
    fun `passwordChanged updates state and clears errors`() = runTest {
        val viewModel = LoginViewModel(successUseCase)
        viewModel.onAction(LoginUiAction.PasswordChanged("abc"))
        assertEquals("abc", viewModel.uiState.value.password)
        assertNull(viewModel.uiState.value.passwordError)
        assertNull(viewModel.uiState.value.loginError)
    }

    @Test
    fun `login with empty fields sets validation errors`() = runTest {
        val viewModel = LoginViewModel(successUseCase)
        viewModel.onAction(LoginUiAction.LoginClicked)
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.isLoading)
        // UseCase validates phone first and returns immediately
        assertNotNull(viewModel.uiState.value.phoneNumberError)
    }

    @Test
    fun `login with valid credentials emits LoginSuccess`() = runTest {
        val viewModel = LoginViewModel(successUseCase)
        viewModel.onAction(LoginUiAction.PhoneNumberChanged("13800138000"))
        viewModel.onAction(LoginUiAction.PasswordChanged("123456"))
        viewModel.onAction(LoginUiAction.LoginClicked)
        advanceUntilIdle()
        val effect = viewModel.effect.first()
        assertTrue(effect is LoginUiEffect.LoginSuccess)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun `login with wrong credentials sets loginError`() = runTest {
        val viewModel = LoginViewModel(errorUseCase)
        viewModel.onAction(LoginUiAction.PhoneNumberChanged("13800138000"))
        viewModel.onAction(LoginUiAction.PasswordChanged("123456"))
        viewModel.onAction(LoginUiAction.LoginClicked)
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.isLoading)
        assertNotNull(viewModel.uiState.value.loginError)
    }
}
