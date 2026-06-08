package com.example.jensenkotlinapp.core.network

/**
 * 网络层默认配置，包括 BaseUrl 和超时值。
 *
 * 当前 DEFAULT_BASE_URL 为 example.com 占位符，未对接真实公网 API。
 * 接入真实后端时修改此常量或通过 AppConfig 注入自定义值。
 */
data class NetworkConfig(
    val baseUrl: String = DEFAULT_BASE_URL,
    val connectTimeoutSeconds: Long = DEFAULT_TIMEOUT_SECONDS,
    val readTimeoutSeconds: Long = DEFAULT_TIMEOUT_SECONDS,
    val writeTimeoutSeconds: Long = DEFAULT_TIMEOUT_SECONDS,
) {
    companion object {
        const val DEFAULT_BASE_URL = "https://example.com/"
        const val DEFAULT_TIMEOUT_SECONDS = 30L
    }
}
