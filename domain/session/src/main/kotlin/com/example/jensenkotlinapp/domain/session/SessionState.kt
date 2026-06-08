package com.example.jensenkotlinapp.domain.session

/**
 * 会话状态的三种离散状态。
 *
 * 状态判断由 [SessionRepositoryImpl] 根据 Token 存在性和过期时间
 * 计算，feature 层只消费最终状态不关心判断逻辑。
 */
enum class SessionStatus {
    LoggedOut,
    LoggedIn,
    Expired,
}

/**
 * 当前会话的完整状态快照。
 *
 * [isLoggedIn] 为向后兼容保留，feature 层应优先使用 [status] 字段。
 * [hasValidToken] 表示 Token 存在且在有效期内。
 */
data class SessionState(
    val isLoggedIn: Boolean,
    val hasValidToken: Boolean = false,
    val status: SessionStatus = SessionStatus.LoggedOut,
)
