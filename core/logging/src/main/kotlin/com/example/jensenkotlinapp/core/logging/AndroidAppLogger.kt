package com.example.jensenkotlinapp.core.logging

import android.util.Log
import com.example.jensenkotlinapp.core.logging.BuildConfig.DEBUG

/**
 * An [AppLogger] implementation backed by [android.util.Log].
 *
 * Log output is only emitted in debug builds. In release builds all calls
 * are no-ops, providing zero runtime overhead.
 *
 * This implementation is suitable for feature and data modules that run on
 * Android. Do **not** use in pure-Kotlin domain modules — prefer [AppLog]
 * which handles platform selection automatically.
 */
class AndroidAppLogger : AppLogger {
    override fun v(
        message: String,
        tag: String,
    ) {
        if (DEBUG) Log.v(tag, message)
    }

    override fun d(
        message: String,
        tag: String,
    ) {
        if (DEBUG) Log.d(tag, message)
    }

    override fun i(
        message: String,
        tag: String,
    ) {
        if (DEBUG) Log.i(tag, message)
    }

    override fun w(
        message: String,
        tag: String,
    ) {
        if (DEBUG) Log.w(tag, message)
    }

    override fun e(
        message: String,
        throwable: Throwable?,
        tag: String,
    ) {
        if (DEBUG) Log.e(tag, message, throwable)
    }
}
