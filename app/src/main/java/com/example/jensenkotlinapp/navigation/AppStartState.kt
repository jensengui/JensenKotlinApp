package com.example.jensenkotlinapp.navigation

/**
 * 应用启动时的导航目标状态，由 [AppNavViewModel] 根据会话状态映射。
 *
 * LoggedIn → 跳转 Home 页；LoggedOut / SessionExpired → 跳转 Login 页；
 * Loading → 显示加载指示器。SessionExpired 和 LoggedOut 在当前实现中
 * 指向同一目标，但保留区分以便后续加入差异化 UI 提示。
 */
sealed interface AppStartState {
    data object Loading : AppStartState

    data object LoggedIn : AppStartState

    data object LoggedOut : AppStartState

    data object SessionExpired : AppStartState
}
