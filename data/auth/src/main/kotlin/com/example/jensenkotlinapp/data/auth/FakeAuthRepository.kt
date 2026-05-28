package com.example.jensenkotlinapp.data.auth

import com.example.jensenkotlinapp.core.common.AppError
import com.example.jensenkotlinapp.core.common.AppResult
import com.example.jensenkotlinapp.core.logging.AppLog
import com.example.jensenkotlinapp.core.model.AuthToken
import com.example.jensenkotlinapp.domain.auth.AuthRepository
import com.example.jensenkotlinapp.domain.auth.LoginResult
import kotlinx.coroutines.delay

/**
 * Fake implementation of [AuthRepository] for development and testing.
 *
 * Login succeeds only for the hard-coded test credentials:
 * - phoneNumber = "13800138000"
 * - password   = "123456"
 *
 * Token refresh succeeds only for `"sample-refresh-token"` (the refresh
 * token returned by a successful login). The refreshed tokens use the
 * `"-refreshed"` suffix.
 *
 * **Limitations (sample-only):**
 * - Does not simulate consecutive refreshes (no token rotation).
 * - Does not simulate refresh-token reuse detection.
 * - A real implementation must handle these via the backend API.
 *
 * All other inputs return [AppError.Business] (login) or
 * [AppError.Unauthorized] (refresh).
 *
 * A delay (1.5s for login, 800ms for refresh) simulates network latency.
 *
 * This class must be replaced with a real remote implementation when the
 * backend API becomes available.
 */
class FakeAuthRepository(
    private val clock: () -> Long = { System.currentTimeMillis() },
) : AuthRepository {
    override suspend fun login(
        phoneNumber: String,
        password: String,
    ): AppResult<LoginResult> {
        AppLog.i("Login attempt")

        delay(LOGIN_DELAY_MS)

        return if (phoneNumber == VALID_PHONE && password == VALID_PASSWORD) {
            AppLog.i("Login succeeded")
            AppResult.Success(
                LoginResult(
                    userId = "user_001",
                    displayName = "测试用户",
                    token =
                        AuthToken(
                            accessToken = "sample-access-token",
                            refreshToken = VALID_REFRESH_TOKEN,
                            expiresAtEpochMillis = clock() + TOKEN_DURATION_MS,
                        ),
                ),
            )
        } else {
            AppLog.i("Login failed — invalid credentials")
            AppResult.Error(AppError.Business(message = "手机号或密码错误"))
        }
    }

    override suspend fun refreshToken(refreshToken: String): AppResult<AuthToken> {
        AppLog.i("Refresh token attempt")
        delay(REFRESH_DELAY_MS)

        return if (refreshToken == VALID_REFRESH_TOKEN) {
            AppLog.i("Token refreshed successfully")
            AppResult.Success(
                AuthToken(
                    accessToken = "sample-access-token-refreshed",
                    refreshToken = "sample-refresh-token-refreshed",
                    expiresAtEpochMillis = clock() + TOKEN_DURATION_MS,
                ),
            )
        } else {
            AppLog.i("Token refresh failed — invalid refresh token")
            AppResult.Error(
                AppError.Unauthorized(message = "登录状态已失效，请重新登录"),
            )
        }
    }

    private companion object {
        private const val LOGIN_DELAY_MS = 1500L
        private const val REFRESH_DELAY_MS = 800L
        private const val VALID_PHONE = "13800138000"
        private const val VALID_PASSWORD = "123456"
        private const val VALID_REFRESH_TOKEN = "sample-refresh-token"
        private const val TOKEN_DURATION_MS = 60 * 60 * 1000L // 1 hour
    }
}
