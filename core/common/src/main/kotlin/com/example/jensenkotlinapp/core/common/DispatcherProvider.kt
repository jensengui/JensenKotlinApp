package com.example.jensenkotlinapp.core.common

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/**
 * Provides [CoroutineDispatcher] instances for launching coroutines.
 *
 * Abstracting dispatcher resolution behind an interface allows production code
 * to inject real dispatchers while tests can inject [kotlinx.coroutines.test.TestDispatcher]
 * via a fake implementation, removing flakiness caused by real threading.
 *
 * This interface intentionally does **not** expose [kotlinx.coroutines.Dispatchers.Main].
 * Keeping `main` out avoids pulling an Android dependency into pure-Kotlin
 * modules that consume this interface. Modules that need the main dispatcher
 * should provide it at the composition / injection site.
 */
interface DispatcherProvider {
    val default: CoroutineDispatcher
    val io: CoroutineDispatcher
}

/**
 * Default implementation of [DispatcherProvider] that returns the real
 * [Dispatchers.Default] and [Dispatchers.IO] dispatchers.
 */
class DefaultDispatcherProvider : DispatcherProvider {
    override val default: CoroutineDispatcher = Dispatchers.Default
    override val io: CoroutineDispatcher = Dispatchers.IO
}
