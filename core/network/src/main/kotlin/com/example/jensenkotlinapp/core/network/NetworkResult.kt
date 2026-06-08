package com.example.jensenkotlinapp.core.network

/**
 * 网络层统一结果封装，供 data 层消费，不能泄漏到 domain/feature。
 *
 * data 层的 Repository 实现负责将 [NetworkResult] 转换为
 * [AppResult][com.example.jensenkotlinapp.core.common.AppResult]，
 * 确保上层模块不感知 Retrofit / OkHttp / 网络错误细节。
 */
sealed interface NetworkResult<out T> {
    data class Success<T>(
        val data: T,
    ) : NetworkResult<T>

    data class Error(
        val error: NetworkError,
    ) : NetworkResult<Nothing>
}
