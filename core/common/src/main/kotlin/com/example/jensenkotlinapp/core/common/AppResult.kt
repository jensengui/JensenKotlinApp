package com.example.jensenkotlinapp.core.common

/**
 * 表示一个操作的统一返回类型，用于替代 try-catch 和异常传播。
 *
 * [AppResult.Success] 包装成功数据，[AppResult.Error] 包装 [AppError]。
 * 所有 UseCase 和 Repository 接口通过此类型返回结果，使得错误处理
 * 在调用链上显式可见。
 *
 * 数据流转方向：data 层 RepositoryImpl → domain 层 UseCase →
 * feature 层 ViewModel，每层都可以在 AppResult 上做模式匹配。
 */
sealed class AppResult<out T> {
    data class Success<T>(
        val data: T,
    ) : AppResult<T>()

    data class Error(
        val error: AppError,
    ) : AppResult<Nothing>()
}

/**
 * 表示应用内部统一的错误类型，共 10 个子类型。
 *
 * data 层会将 [NetworkError] 或异常转换为 AppError 后向上传播。
 * feature 层通过 [ErrorMessageMapper] 将 AppError 映射为用户可读
 * 文案，不应直接展示 [message] 或子类型名称。
 *
 * [AppError.Unauthorized] 与 [AppError.SessionExpired] 的区别：
 * - Unauthorized 来自网络层 HTTP 401 响应，不自动清除本地会话。
 * - SessionExpired 来自本地 Token 过期时间判断。
 */
sealed class AppError {
    abstract val message: String?

    data class Network(
        override val message: String? = null,
        val cause: Throwable? = null,
    ) : AppError()

    data class Server(
        val code: Int,
        override val message: String? = null,
    ) : AppError()

    data class Unauthorized(
        override val message: String? = null,
    ) : AppError()

    data class Forbidden(
        override val message: String? = null,
    ) : AppError()

    data class NotFound(
        override val message: String? = null,
    ) : AppError()

    data class Validation(
        val field: String? = null,
        override val message: String? = null,
    ) : AppError()

    data class Business(
        val code: String? = null,
        override val message: String? = null,
    ) : AppError()

    data class Serialization(
        override val message: String? = null,
    ) : AppError()

    data class SessionExpired(
        override val message: String? = null,
    ) : AppError()

    data class Unknown(
        override val message: String? = null,
        val cause: Throwable? = null,
    ) : AppError()
}
