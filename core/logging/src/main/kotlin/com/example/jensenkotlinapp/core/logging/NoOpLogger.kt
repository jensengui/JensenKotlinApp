package com.example.jensenkotlinapp.core.logging

/**
 * A no-op [AppLogger] implementation that discards all log calls.
 *
 * Used by [AppLog] in release builds to guarantee zero runtime overhead
 * without any conditional checks. This is also a safe default for testing
 * when a logger is required but output is not desired.
 */
class NoOpLogger : AppLogger {
    override fun v(
        message: String,
        tag: String,
    ) = Unit

    override fun d(
        message: String,
        tag: String,
    ) = Unit

    override fun i(
        message: String,
        tag: String,
    ) = Unit

    override fun w(
        message: String,
        tag: String,
    ) = Unit

    override fun e(
        message: String,
        throwable: Throwable?,
        tag: String,
    ) = Unit
}
