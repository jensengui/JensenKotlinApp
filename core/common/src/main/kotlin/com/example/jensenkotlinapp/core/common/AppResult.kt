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
 * Every subclass carries a human-readable [message]. Currently supports
 * five categories:
 * - **Network**: connectivity failures (with optional root cause).
 * - **Server**: HTTP-level errors with a status code.
 * - **Validation**: input validation failures (carries a [field] name).
 * - **Business**: business-rule violations (e.g. wrong credentials).
 * - **Unknown**: unexpected errors that do not fall into the above.
 *
 * Raw platform/library exceptions should be converted into [AppError]
 * before propagating to upper layers.
 */
sealed class AppError {
    abstract val message: String

    data class Network(
        override val message: String,
        val cause: Throwable? = null,
    ) : AppError()

    data class Server(
        val code: Int,
        override val message: String,
    ) : AppError()

    data class Validation(
        val field: String,
        override val message: String,
    ) : AppError()

    data class Business(
        override val message: String,
    ) : AppError()

    data class Unknown(
        override val message: String,
        val cause: Throwable? = null,
    ) : AppError()
}
