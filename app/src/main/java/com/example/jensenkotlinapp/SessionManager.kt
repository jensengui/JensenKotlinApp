package com.example.jensenkotlinapp

/** In-memory login session state. Not exposed to feature modules. */
class SessionManager {
    private var _isLoggedIn = false
    val isLoggedIn: Boolean get() = _isLoggedIn

    fun markLoggedIn() {
        _isLoggedIn = true
    }

    fun clearSession() {
        _isLoggedIn = false
    }
}
