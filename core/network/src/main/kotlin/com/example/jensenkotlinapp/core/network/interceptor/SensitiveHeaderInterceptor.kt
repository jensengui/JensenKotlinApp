package com.example.jensenkotlinapp.core.network.interceptor

import okhttp3.Interceptor
import okhttp3.Response

/**
 * OkHttp 拦截器，移除请求中的敏感 Header（Cookie / Set-Cookie）。
 *
 * 目的：防止 Cookie 被意外持久化或泄漏到日志中。该拦截器在
 * [OkHttpClientFactory] 中默认注册，影响所有通过该 Client 发出的请求。
 *
 * 注意：此拦截器只移除 Header，不做 Token 注入。
 * Token 注入由 [AuthorizationHeaderInterceptor] 负责。
 */
class SensitiveHeaderInterceptor : Interceptor {
    private val blockedHeaders = setOf("Cookie", "Set-Cookie")

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        var builder = request.newBuilder()
        for (header in blockedHeaders) {
            builder = builder.removeHeader(header)
        }
        return chain.proceed(builder.build())
    }
}
