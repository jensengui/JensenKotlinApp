package com.example.jensenkotlinapp.core.logging

/**
 * Log severity levels, ordered from most verbose to most severe.
 *
 * Used by [AppLogger] implementations that support runtime level filtering.
 */
enum class LogLevel {
    VERBOSE,
    DEBUG,
    INFO,
    WARN,
    ERROR,
    ASSERT,
}
