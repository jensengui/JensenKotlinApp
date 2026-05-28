package com.example.jensenkotlinapp.domain.auth

import com.example.jensenkotlinapp.core.common.AppError
import com.example.jensenkotlinapp.core.common.AppResult
import com.example.jensenkotlinapp.core.model.AuthToken
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

private val sampleToken = AuthToken("sample-access", "sample-refresh", 2000000000000L)

class LoginUseCaseTest {
    private val successRepository =
        object : AuthRepository {
            override suspend fun login(
                phoneNumber: String,
                password: String,
            ): AppResult<LoginResult> = AppResult.Success(LoginResult("user_001", "Test", sampleToken))

            override suspend fun refreshToken(refreshToken: String): AppResult<AuthToken> =
                AppResult.Error(AppError.Unauthorized())
        }

    private val errorRepository =
        object : AuthRepository {
            override suspend fun login(
                phoneNumber: String,
                password: String,
            ): AppResult<LoginResult> = AppResult.Error(AppError.Business("手机号或密码错误"))

            override suspend fun refreshToken(refreshToken: String): AppResult<AuthToken> =
                AppResult.Error(AppError.Unauthorized())
        }

    @Test
    fun `empty phone returns validation error`() =
        runTest {
            val useCase = LoginUseCase(successRepository)
            val result = useCase(phoneNumber = "", password = "123456")
            val error = (result as AppResult.Error).error as AppError.Validation
            assertEquals("phoneNumber", error.field)
        }

    @Test
    fun `short phone returns validation error`() =
        runTest {
            val useCase = LoginUseCase(successRepository)
            val result = useCase(phoneNumber = "12345", password = "123456")
            val error = (result as AppResult.Error).error as AppError.Validation
            assertEquals("phoneNumber", error.field)
        }

    @Test
    fun `empty password returns validation error`() =
        runTest {
            val useCase = LoginUseCase(successRepository)
            val result = useCase(phoneNumber = "13800138000", password = "")
            val error = (result as AppResult.Error).error as AppError.Validation
            assertEquals("password", error.field)
        }

    @Test
    fun `short password returns validation error`() =
        runTest {
            val useCase = LoginUseCase(successRepository)
            val result = useCase(phoneNumber = "13800138000", password = "123")
            val error = (result as AppResult.Error).error as AppError.Validation
            assertEquals("password", error.field)
        }

    @Test
    fun `valid input delegates to repository and returns success`() =
        runTest {
            val useCase = LoginUseCase(successRepository)
            val result = useCase(phoneNumber = "13800138000", password = "123456")
            assertTrue(result is AppResult.Success)
            assertEquals("user_001", (result as AppResult.Success).data.userId)
        }

    @Test
    fun `successful login result contains token`() =
        runTest {
            val useCase = LoginUseCase(successRepository)
            val result = useCase(phoneNumber = "13800138000", password = "123456")
            assertTrue(result is AppResult.Success)
            val token = (result as AppResult.Success).data.token
            assertNotNull(token)
            assertEquals("sample-access", token.accessToken)
        }

    @Test
    fun `valid input delegates to repository and returns error`() =
        runTest {
            val useCase = LoginUseCase(errorRepository)
            val result = useCase(phoneNumber = "13800138000", password = "123456")
            assertTrue(result is AppResult.Error)
            assertTrue((result as AppResult.Error).error is AppError.Business)
        }
}
