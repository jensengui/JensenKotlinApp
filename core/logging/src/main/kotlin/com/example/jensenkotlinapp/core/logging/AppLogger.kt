package com.example.jensenkotlinapp.core.logging

/**
 * Application-wide logging interface.
 *
 * Implementations control where log output goes (e.g. logcat, file, remote)
 * and under what conditions it is emitted. Prefer using [AppLog] rather than
 * accessing an [AppLogger] implementation directly.
 *
 * Example usage:
 * ```
 * AppLog.i("User logged in")
 * AppLog.w("Token expired, refreshing", tag = "Auth")
 * AppLog.e("Request failed", exception, tag = "Api")
 * ```
 */
interface AppLogger {
    /** Log a verbose message. */
    fun v(
        message: String,
        tag: String = DEFAULT_TAG,
    )

    /** Log a debug message. */
    fun d(
        message: String,
        tag: String = DEFAULT_TAG,
    )

    /** Log an info message. */
    fun i(
        message: String,
        tag: String = DEFAULT_TAG,
    )

    /** Log a warning message. */
    fun w(
        message: String,
        tag: String = DEFAULT_TAG,
    )

    /** Log an error message with an optional [throwable]. */
    fun e(
        message: String,
        throwable: Throwable? = null,
        tag: String = DEFAULT_TAG,
    )

    companion object {
        internal const val DEFAULT_TAG = "JensenKotlinApp"
    }
}
