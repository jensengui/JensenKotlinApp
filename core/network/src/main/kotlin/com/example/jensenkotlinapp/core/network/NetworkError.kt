package com.example.jensenkotlinapp.core.network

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
