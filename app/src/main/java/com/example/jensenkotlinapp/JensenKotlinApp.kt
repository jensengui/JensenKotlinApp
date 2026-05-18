package com.example.jensenkotlinapp

import android.app.Application
import com.example.jensenkotlinapp.data.auth.FakeAuthRepository
import com.example.jensenkotlinapp.domain.auth.LoginUseCase

/**
 * Application-level container for manual dependency injection.
 *
 * Owns singleton instances of repositories, use cases, and other
 * long-lived dependencies. Replaced by Hilt in a future phase.
 */
class JensenKotlinApp : Application() {

    /** Shared dependency graph. */
    val container: AppContainer by lazy { AppContainer() }

    /** Temporary composition root for the current phase. */
    inner class AppContainer {
        val authRepository = FakeAuthRepository()
        val loginUseCase = LoginUseCase(authRepository)
        val sessionManager = SessionManager()
    }
}
