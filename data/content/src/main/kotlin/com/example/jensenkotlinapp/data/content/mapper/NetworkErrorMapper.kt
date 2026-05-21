package com.example.jensenkotlinapp.data.content.mapper

import com.example.jensenkotlinapp.core.common.AppError
import com.example.jensenkotlinapp.core.network.NetworkError

internal fun NetworkError.toAppError(): AppError {
    return when (this) {
        is NetworkError.NetworkUnavailable -> AppError.Network(message = message)
        is NetworkError.Timeout -> AppError.Network(message = message)
        is NetworkError.Unauthorized -> AppError.Network(message = message)
        is NetworkError.Forbidden -> AppError.Server(code = 403, message = message)
        is NetworkError.NotFound -> AppError.Server(code = 404, message = message)
        is NetworkError.ServerError -> AppError.Server(code = code, message = message)
        is NetworkError.SerializationError -> AppError.Unknown(message = message)
        is NetworkError.Unknown -> AppError.Unknown(message = message)
    }
}
