package com.example.jensenkotlinapp.data.auth

import com.example.jensenkotlinapp.core.common.AppError
import com.example.jensenkotlinapp.core.common.AppResult
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FakeAuthRepositoryTest {
    private val fixedClock: () -> Long = { 1000000000000L }
    private val repository = FakeAuthRepository(clock = fixedClock)

    @Test
    fun `correct credentials return success`() =
        runTest {
            val result = repository.login("13800138000", "123456")
            assertTrue(result is AppResult.Success)
            assertEquals("user_001", (result as AppResult.Success).data.userId)
        }

    @Test
    fun `successful login returns token`() =
        runTest {
            val result = repository.login("13800138000", "123456")
            assertTrue(result is AppResult.Success)
            val token = (result as AppResult.Success).data.token
            assertNotNull(token)
            assertEquals("sample-access-token", token.accessToken)
            assertEquals("sample-refresh-token", token.refreshToken)
            // expiresAt = clock + 1 hour
            assertEquals(fixedClock() + 60 * 60 * 1000L, token.expiresAtEpochMillis)
        }

    @Test
    fun `wrong password returns business error`() =
        runTest {
            val result = repository.login("13800138000", "wrong")
            assertTrue(result is AppResult.Error)
            assertTrue((result as AppResult.Error).error is AppError.Business)
        }

    @Test
    fun `unknown phone returns business error`() =
        runTest {
            val result = repository.login("10000000000", "123456")
            assertTrue(result is AppResult.Error)
            assertTrue((result as AppResult.Error).error is AppError.Business)
        }

    // --- refresh token tests ---

    @Test
    fun `refreshToken with valid token returns success`() =
        runTest {
            val result = repository.refreshToken("sample-refresh-token")
            assertTrue(result is AppResult.Success)
            val token = (result as AppResult.Success).data
            assertEquals("sample-access-token-refreshed", token.accessToken)
            assertEquals("sample-refresh-token-refreshed", token.refreshToken)
        }

    @Test
    fun `refreshed token has valid expiresAt`() =
        runTest {
            val result = repository.refreshToken("sample-refresh-token")
            assertTrue(result is AppResult.Success)
            val token = (result as AppResult.Success).data
            assertTrue(token.expiresAtEpochMillis > fixedClock())
            assertEquals(fixedClock() + 60 * 60 * 1000L, token.expiresAtEpochMillis)
        }

    @Test
    fun `refreshed refreshToken is also updated`() =
        runTest {
            val result = repository.refreshToken("sample-refresh-token")
            assertTrue(result is AppResult.Success)
            val token = (result as AppResult.Success).data
            assertEquals("sample-refresh-token-refreshed", token.refreshToken)
        }

    @Test
    fun `refreshToken with invalid token returns Unauthorized`() =
        runTest {
            val result = repository.refreshToken("wrong-token")
            assertTrue(result is AppResult.Error)
            val error = (result as AppResult.Error).error
            assertTrue(error is AppError.Unauthorized)
        }

    @Test
    fun `refreshToken success uses clock injection`() =
        runTest {
            val result = repository.refreshToken("sample-refresh-token")
            assertTrue(result is AppResult.Success)
            val token = (result as AppResult.Success).data
            // expiresAt should be exactly clock + 1h, confirming clock injection
            assertEquals(fixedClock() + TOKEN_DURATION, token.expiresAtEpochMillis)
        }

    private companion object {
        private const val TOKEN_DURATION = 60 * 60 * 1000L
    }
}
