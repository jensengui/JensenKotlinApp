package com.example.jensenkotlinapp.core.network

/**
 * 网络层错误分类，只在 core:network 和 data 层内部使用。
 *
 * 与 [AppError][com.example.jensenkotlinapp.core.common.AppError] 的
 * 区别：[NetworkError] 描述网络传输层面的问题（超时、HTTP 状态码、
 * 序列化失败等），由 data 层 Mapper 转换为 AppError 后再暴露给上层。
 */
sealed class NetworkError(
    open val message: String,
) {
    data class NetworkUnavailable(
        override val message: String,
    ) : NetworkError(message)

    data class Timeout(
        override val message: String,
    ) : NetworkError(message)

    data class Unauthorized(
        override val message: String,
    ) : NetworkError(message)

    data class Forbidden(
        override val message: String,
    ) : NetworkError(message)

    data class NotFound(
        override val message: String,
    ) : NetworkError(message)

    data class ServerError(
        val code: Int,
        override val message: String,
    ) : NetworkError(message)

    data class SerializationError(
        override val message: String,
    ) : NetworkError(message)

    data class Unknown(
        override val message: String,
    ) : NetworkError(message)
}
