package com.example.jensenkotlinapp.core.network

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
