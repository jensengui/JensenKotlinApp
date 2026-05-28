package com.example.jensenkotlinapp.core.network.interceptor

import okhttp3.Interceptor
import okhttp3.Response

/**
 * OkHttp interceptor that injects an Authorization Bearer header.
 *
 * **Not yet integrated into [OkHttpClientFactory].** This class is
 * defined and tested but intentionally left unregistered in the OkHttp
 * pipeline. The token provider is a synchronous lambda; real token
 * sources (e.g. DataStore) are asynchronous via Flow, and bridging
 * them synchronously (e.g. with runBlocking) is not recommended.
 *
 * Integration plan:
 * - When a real Auth API is connected, provide a synchronous token
 *   provider (e.g. an in-memory cached token refreshed by an Authenticator).
 * - Register this interceptor in OkHttpClientFactory.
 *
 * Behavior:
 * - If tokenProvider returns null or blank, no Authorization header is added.
 * - If the request already has an Authorization header, it is overwritten
 *   to ensure the latest token is used.
 */
class AuthorizationHeaderInterceptor(
    private val tokenProvider: () -> String?,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = tokenProvider()
        val request =
            if (token.isNullOrBlank()) {
                chain.request()
            } else {
                chain
                    .request()
                    .newBuilder()
                    .header("Authorization", "Bearer $token")
                    .build()
            }
        return chain.proceed(request)
    }
}
