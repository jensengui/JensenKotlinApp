package com.example.jensenkotlinapp.core.logging

import com.example.jensenkotlinapp.core.logging.BuildConfig.DEBUG

/**
 * Singleton application-wide logging facade.
 *
 * Delegates all calls to an [AppLogger] instance selected at load time:
 * - **Debug builds** → [AndroidAppLogger] — outputs to logcat.
 * - **Release builds** → [NoOpLogger] — discards all calls.
 *
 * Use this object in feature, data, and Android-supporting core modules:
 * ```
 * AppLog.i("MainActivity created")
 * AppLog.w("Slow query detected", tag = "Database")
 * ```
 *
 * Do **not** reference this object in pure-Kotlin domain modules, as it
 * depends on the Android SDK through [AndroidAppLogger].
 */
object AppLog : AppLogger by createLogger()

private fun createLogger(): AppLogger {
    return if (DEBUG) AndroidAppLogger() else NoOpLogger()
}
