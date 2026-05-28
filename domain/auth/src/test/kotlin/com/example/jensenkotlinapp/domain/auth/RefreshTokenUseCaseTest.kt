package com.example.jensenkotlinapp.domain.auth

import com.example.jensenkotlinapp.core.common.AppError
import com.example.jensenkotlinapp.core.common.AppResult
import com.example.jensenkotlinapp.core.model.AuthToken
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RefreshTokenUseCaseTest {
    private val refreshedToken = AuthToken("new-access", "new-refresh", 3000000000000L)

    private val successRepo =
        object : AuthRepository {
            override suspend fun login(
                phoneNumber: String,
                password: String,
            ): AppResult<LoginResult> = AppResult.Success(LoginResult("id", "name", refreshedToken))

            override suspend fun refreshToken(refreshToken: String): AppResult<AuthToken> =
                AppResult.Success(refreshedToken)
        }

    private val errorRepo =
        object : AuthRepository {
            override suspend fun login(
                phoneNumber: String,
                password: String,
            ): AppResult<LoginResult> = AppResult.Error(AppError.Business("error"))

            override suspend fun refreshToken(refreshToken: String): AppResult<AuthToken> =
                AppResult.Error(AppError.Unauthorized("登录状态已失效，请重新登录"))
        }

    @Test
    fun `blank refreshToken returns Validation error`() =
        runTest {
            val useCase = RefreshTokenUseCase(successRepo)
            val result = useCase("")
            assertTrue(result is AppResult.Error)
            val error = (result as AppResult.Error).error
            assertTrue(error is AppError.Validation)
            assertEquals("refreshToken", (error as AppError.Validation).field)
        }

    @Test
    fun `whitespace-only refreshToken returns Validation error`() =
        runTest {
            val useCase = RefreshTokenUseCase(successRepo)
            val result = useCase("   ")
            assertTrue(result is AppResult.Error)
            val error = (result as AppResult.Error).error
            assertTrue(error is AppError.Validation)
        }

    @Test
    fun `valid refreshToken delegates to repository and returns success`() =
        runTest {
            val useCase = RefreshTokenUseCase(successRepo)
            val result = useCase("valid-refresh-token")
            assertTrue(result is AppResult.Success)
            val token = (result as AppResult.Success).data
            assertEquals("new-access", token.accessToken)
            assertEquals("new-refresh", token.refreshToken)
        }

    @Test
    fun `invalid refreshToken returns repository error`() =
        runTest {
            val useCase = RefreshTokenUseCase(errorRepo)
            val result = useCase("invalid-token")
            assertTrue(result is AppResult.Error)
            val error = (result as AppResult.Error).error
            assertTrue(error is AppError.Unauthorized)
        }
}
