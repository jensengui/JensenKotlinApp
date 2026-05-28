package com.example.jensenkotlinapp.data.content.mapper

import com.example.jensenkotlinapp.core.common.AppError
import com.example.jensenkotlinapp.core.network.NetworkError

internal fun NetworkError.toAppError(): AppError {
    return when (this) {
        is NetworkError.NetworkUnavailable -> AppError.Network(message = message)
        is NetworkError.Timeout -> AppError.Network(message = message)
        is NetworkError.Unauthorized -> AppError.Unauthorized(message = message)
        is NetworkError.Forbidden -> AppError.Forbidden(message = message)
        is NetworkError.NotFound -> AppError.NotFound(message = message)
        is NetworkError.ServerError -> AppError.Server(code = code, message = message)
        is NetworkError.SerializationError -> AppError.Serialization(message = message)
        is NetworkError.Unknown -> AppError.Unknown(message = message)
    }
}
