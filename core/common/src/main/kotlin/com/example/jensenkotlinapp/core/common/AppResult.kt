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
    data class Success<T>(
        val data: T,
    ) : AppResult<T>()

    data class Error(
        val error: AppError,
    ) : AppResult<Nothing>()
}

/**
 * A sealed type representing the category and details of an error.
 *
 * Every subclass carries an optional human-readable [message]. When message
 * is null, [ErrorMessageMapper] provides a default user-facing string.
 *
 * Categories:
 * - **Network**: connectivity failures (with optional root cause).
 * - **Server**: HTTP-level errors with a status code.
 * - **Unauthorized**: request not authorized (typically HTTP 401).
 * - **Forbidden**: access denied (typically HTTP 403).
 * - **NotFound**: resource not found (typically HTTP 404).
 * - **Validation**: input validation failures (carries a [field] name).
 * - **Business**: business-rule violations (e.g. wrong credentials).
 * - **Serialization**: data serialization/deserialization failures.
 * - **SessionExpired**: local session token has expired.
 * - **Unknown**: unexpected errors that do not fall into the above.
 *
 * [Unauthorized] and [SessionExpired] are distinct:
 * - Unauthorized comes from the network layer (HTTP 401) and does not
 *   automatically clear the session.
 * - SessionExpired comes from local token-expiry judgement or a future
 *   401 auto-clear strategy.
 *
 * Raw platform/library exceptions should be converted into [AppError]
 * before propagating to upper layers.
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
