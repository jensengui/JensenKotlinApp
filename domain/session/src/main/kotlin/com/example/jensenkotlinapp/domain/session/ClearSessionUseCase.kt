package com.example.jensenkotlinapp.domain.session

/**
 * 清除当前会话（退出登录）。
 *
 * 由 AppNavViewModel.onLogout 调用。内部委托
 * [SessionRepository.clearSession]，同时清除 Token 和会话状态。
 */
class ClearSessionUseCase(
    private val repository: SessionRepository,
) {
    suspend operator fun invoke() {
        repository.clearSession()
    }
}
