package com.example.jensenkotlinapp.core.network

import com.example.jensenkotlinapp.core.network.interceptor.SensitiveHeaderInterceptor
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient

object OkHttpClientFactory {

    fun create(
        connectTimeoutSeconds: Long = NetworkConfig.DEFAULT_TIMEOUT_SECONDS,
        readTimeoutSeconds: Long = NetworkConfig.DEFAULT_TIMEOUT_SECONDS,
        writeTimeoutSeconds: Long = NetworkConfig.DEFAULT_TIMEOUT_SECONDS,
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(connectTimeoutSeconds, TimeUnit.SECONDS)
            .readTimeout(readTimeoutSeconds, TimeUnit.SECONDS)
            .writeTimeout(writeTimeoutSeconds, TimeUnit.SECONDS)
            .addInterceptor(SensitiveHeaderInterceptor())
            .build()
    }
}
