package com.example.jensenkotlinapp.domain.auth

import com.example.jensenkotlinapp.core.common.AppError
import com.example.jensenkotlinapp.core.common.AppResult
import com.example.jensenkotlinapp.core.model.AuthToken

/**
 * Refreshes an expired or about-to-expire access token using a refresh token.
 *
 * Validates that [refreshToken] is not blank before delegating to
 * [AuthRepository]. The [AppError.Validation.field] value `"refreshToken"`
 * is an internal semantic marker for the domain layer and is not displayed
 * directly to the user — UI layers use [ErrorMessageMapper][com.example.jensenkotlinapp.core.common.ErrorMessageMapper]
 * for user-facing text.
 *
 * This use case is an atomic capability. It is **not** wired into any
 * automatic refresh pipeline (no OkHttp Authenticator, no ViewModel trigger).
 * It will be invoked later by a TokenProvider / Authenticator / 401-handling
 * strategy in a future stage.
 */
class RefreshTokenUseCase(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(refreshToken: String): AppResult<AuthToken> {
        if (refreshToken.isBlank()) {
            return AppResult.Error(
                AppError.Validation(field = "refreshToken", message = "刷新凭证不能为空"),
            )
        }
        return repository.refreshToken(refreshToken)
    }
}
