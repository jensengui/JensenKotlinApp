package com.example.jensenkotlinapp.domain.auth

import com.example.jensenkotlinapp.core.model.AuthToken

/**
 * 登录成功后的返回结果，包含用户标识和认证 Token。
 *
 * 由 [AuthRepository] 返回，通过 [LoginUseCase] 传递至
 * LoginViewModel。ViewModel 负责将 Token 写入 SessionRepository，
 * 不应将 [token] 字段进入 UiState 或 Contract。
 */
data class LoginResult(
    val userId: String,
    val displayName: String,
    val token: AuthToken,
)
