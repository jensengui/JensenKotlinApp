package com.example.jensenkotlinapp.core.model

/**
 * 跨模块共享的认证 Token 数据模型。
 *
 * 该数据类在 core:model 中定义，被 domain、data、core:security
 * 等模块共同引用。Token 属于敏感数据，不得进入 UiState 或
 * Contract，只应在 ViewModel → UseCase → Repository 链上流转。
 *
 * [expiresAtEpochMillis] 为 UTC epoch 毫秒，由 FakeAuthRepository
 * 使用当前时钟 + 1 小时计算，仅用于演示 SessionStatus.Expired 的
 * 状态切换逻辑。
 */
data class AuthToken(
    val accessToken: String,
    val refreshToken: String,
    val expiresAtEpochMillis: Long,
)
