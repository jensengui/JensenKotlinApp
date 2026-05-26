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
 * Succeeds only for the hard-coded test credentials:
 * - phoneNumber = "13800138000"
 * - password   = "123456"
 *
 * All other inputs return [AppError.Business] with a generic error message.
 * A 1.5-second delay simulates network latency.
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
                    token = AuthToken(
                        accessToken = "sample-access-token",
                        refreshToken = "sample-refresh-token",
                        expiresAtEpochMillis = clock() + TOKEN_DURATION_MS,
                    ),
                ),
            )
        } else {
            AppLog.i("Login failed — invalid credentials")
            AppResult.Error(AppError.Business(message = "手机号或密码错误"))
        }
    }

    private companion object {
        private const val LOGIN_DELAY_MS = 1500L
        private const val VALID_PHONE = "13800138000"
        private const val VALID_PASSWORD = "123456"
        private const val TOKEN_DURATION_MS = 60 * 60 * 1000L // 1 hour
    }
}
