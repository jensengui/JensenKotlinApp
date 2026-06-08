package com.example.jensenkotlinapp.core.network

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/**
 * Retrofit 实例工厂，封装 JSON 序列化配置和 BaseUrl 绑定。
 *
 * 使用 kotlinx.serialization 作为 Converter，默认配置
 * ignoreUnknownKeys = true（向前兼容）、coerceInputValues = true
 * （空值容错）。data 层通过此工厂创建 Retrofit 实例后调用
 * `retrofit.create(ApiService::class.java)` 获取 API 接口代理。
 */
object RetrofitFactory {
    private val defaultJson =
        Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
            encodeDefaults = true
        }

    fun create(
        baseUrl: String = NetworkConfig.DEFAULT_BASE_URL,
        okHttpClient: OkHttpClient = OkHttpClientFactory.create(),
        json: Json = defaultJson,
    ): Retrofit =
        Retrofit
            .Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
}
