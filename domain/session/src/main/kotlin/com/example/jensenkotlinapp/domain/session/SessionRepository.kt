package com.example.jensenkotlinapp.domain.session

import com.example.jensenkotlinapp.core.model.AuthToken
import kotlinx.coroutines.flow.Flow

/**
 * 定义会话状态管理的仓储契约。
 *
 * 该接口位于 domain 层，feature 通过 UseCase 间接依赖它。
 * data 层的 [SessionRepositoryImpl] 基于 [SecureTokenStorage]
 * 实现，将 Token 存在性 + 过期时间映射为 [SessionState]。
 *
 * [observeSession] 返回 Flow，支持响应式订阅登录状态变化。
 */
interface SessionRepository {
    fun observeSession(): Flow<SessionState>

    suspend fun markLoggedIn(token: AuthToken)

    suspend fun clearSession()
}
