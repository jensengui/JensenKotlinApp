package com.example.jensenkotlinapp.domain.auth

import com.example.jensenkotlinapp.core.common.AppError
import com.example.jensenkotlinapp.core.common.AppResult

/**
 * Use case for authenticating a user with a phone number and password.
 *
 * Validates inputs before delegating to the [AuthRepository]:
 * - Phone number must not be blank and must be at least 11 characters.
 * - Password must not be blank and must be at least 6 characters.
 *
 * Input validation failures return [AppError.Validation] with the
 * offending [AppError.Validation.field] name so callers can map
 * errors to the correct UI widget.
 */
class LoginUseCase(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(
        phoneNumber: String,
        password: String,
    ): AppResult<LoginResult> {
        if (phoneNumber.isBlank()) {
            return AppResult.Error(
                AppError.Validation(field = "phoneNumber", message = "请输入手机号"),
            )
        }
        if (phoneNumber.length < 11) {
            return AppResult.Error(
                AppError.Validation(field = "phoneNumber", message = "手机号格式不正确"),
            )
        }
        if (password.isBlank()) {
            return AppResult.Error(
                AppError.Validation(field = "password", message = "请输入密码"),
            )
        }
        if (password.length < 6) {
            return AppResult.Error(
                AppError.Validation(field = "password", message = "密码长度不能少于6位"),
            )
        }
        return authRepository.login(phoneNumber, password)
    }
}
