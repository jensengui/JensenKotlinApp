package com.example.jensenkotlinapp.domain.session

import kotlinx.coroutines.flow.Flow

/**
 * 以响应式方式观察当前会话状态。
 *
 * 内部委托 [SessionRepository.observeSession]，返回
 * Flow<SessionState>，供 AppNavViewModel 判断启动目标页面。
 * 不涉及任何状态修改逻辑。
 */
class ObserveSessionUseCase(
    private val repository: SessionRepository,
) {
    operator fun invoke(): Flow<SessionState> = repository.observeSession()
}
