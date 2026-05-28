package com.example.jensenkotlinapp.core.common

/**
 * Maps [AppError] subtypes to user-facing Chinese error messages.
 *
 * **This is a sample implementation.** The default messages are hard-coded
 * Chinese strings. For production i18n, replace this with Android string
 * resources or a UI-layer mapper that accepts a [Context].
 *
 * Rules:
 * - Custom [AppError.message] takes priority over default text.
 * - No stacktrace or internal exception details are exposed to the user.
 * - No token, phone number, password, or Authorization header is included.
 */
object ErrorMessageMapper {

    fun toUserMessage(error: AppError): String {
        return when (error) {
            is AppError.Network -> error.message ?: "网络连接异常，请稍后重试"
            is AppError.Server -> error.message ?: "服务器异常，请稍后重试"
            is AppError.Unauthorized -> error.message ?: "登录状态已失效，请重新登录"
            is AppError.Forbidden -> error.message ?: "暂无权限访问该内容"
            is AppError.NotFound -> error.message ?: "未找到相关内容"
            is AppError.Validation -> error.message ?: "输入内容不符合要求"
            is AppError.Business -> error.message ?: "操作暂时无法完成"
            is AppError.Serialization -> error.message ?: "数据解析失败，请稍后重试"
            is AppError.SessionExpired -> error.message ?: "登录已过期，请重新登录"
            is AppError.Unknown -> error.message ?: "发生未知错误，请稍后重试"
        }
    }
}
