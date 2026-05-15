package com.example.jensenkotlinapp.core.common

/**
 * A sealed result type that represents the outcome of an operation.
 *
 * `AppResult.Success` wraps the expected data, while `AppResult.Error` wraps an
 * [AppError] describing what went wrong. This unified pattern avoids throwing
 * exceptions for expected failure modes and makes error handling explicit at
 * the call site.
 */
sealed class AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>()
    data class Error(val error: AppError) : AppResult<Nothing>()
}

/**
 * A sealed type representing the category and details of an error.
 *
 * Currently supports three categories:
 * - **Network**: connectivity failures (with optional root cause).
 * - **Server**: HTTP-level errors with a status code.
 * - **Unknown**: unexpected errors that do not fall into the above categories.
 *
 * Additional categories (e.g. serialization, auth) can be added as the project
 * evolves. Raw platform/library exceptions should be converted into [AppError]
 * before propagating to upper layers.
 */
sealed class AppError {
    data class Network(val message: String, val cause: Throwable? = null) : AppError()
    data class Server(val code: Int, val message: String) : AppError()
    data class Unknown(val cause: Throwable? = null) : AppError()
}
