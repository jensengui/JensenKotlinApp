package com.example.jensenkotlinapp.core.network

import com.example.jensenkotlinapp.core.network.interceptor.SensitiveHeaderInterceptor
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

/**
 * OkHttpClient 工厂，统一配置超时和通用拦截器。
 *
 * 当前注册的拦截器：[SensitiveHeaderInterceptor]（移除 Cookie /
 * Set-Cookie 头）。AuthorizationHeaderInterceptor 虽已定义
 * 但未注册，原因是 Token 来源（DataStore Flow）为异步，与
 * Interceptor 的同步 API 不兼容，将在后续阶段解决。
 *
 * 默认超时值由 [NetworkConfig.DEFAULT_TIMEOUT_SECONDS] 定义。
 */
object OkHttpClientFactory {
    fun create(
        connectTimeoutSeconds: Long = NetworkConfig.DEFAULT_TIMEOUT_SECONDS,
        readTimeoutSeconds: Long = NetworkConfig.DEFAULT_TIMEOUT_SECONDS,
        writeTimeoutSeconds: Long = NetworkConfig.DEFAULT_TIMEOUT_SECONDS,
    ): OkHttpClient =
        OkHttpClient
            .Builder()
            .connectTimeout(connectTimeoutSeconds, TimeUnit.SECONDS)
            .readTimeout(readTimeoutSeconds, TimeUnit.SECONDS)
            .writeTimeout(writeTimeoutSeconds, TimeUnit.SECONDS)
            .addInterceptor(SensitiveHeaderInterceptor())
            .build()
}
