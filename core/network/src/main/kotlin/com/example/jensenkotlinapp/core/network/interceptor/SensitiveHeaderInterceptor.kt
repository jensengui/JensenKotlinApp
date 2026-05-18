package com.example.jensenkotlinapp.core.network.interceptor

import okhttp3.Interceptor
import okhttp3.Response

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
