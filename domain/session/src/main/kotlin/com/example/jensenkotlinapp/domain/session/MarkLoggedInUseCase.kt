package com.example.jensenkotlinapp.domain.session

import com.example.jensenkotlinapp.core.model.AuthToken

/**
 * 将登录成功后的 Token 写入会话存储。
 *
 * 由 LoginViewModel 在登录成功后调用。内部委托
 * [SessionRepository.markLoggedIn]，触发 observeSession Flow 重放。
 */
class MarkLoggedInUseCase(
    private val repository: SessionRepository,
) {
    suspend operator fun invoke(token: AuthToken) {
        repository.markLoggedIn(token)
    }
}
