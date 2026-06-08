package com.example.jensenkotlinapp.core.network

import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

/**
 * 安全调用 Retrofit 请求，将各类异常统一转换为 [NetworkResult.Error]。
 *
 * 捕获链路：SocketTimeoutException → IOException → HttpException →
 * SerializationException → 兜底 Exception。data 层的
 * RetrofitContentRemoteDataSource 通过此函数执行所有网络请求，
 * 避免 try-catch 散落在各调用点。
 *
 * 注意：此函数不处理 401 自动刷新 Token 或重试逻辑，这些属于
 * OkHttp Authenticator 层的职责，当前项目未实现。
 */
suspend inline fun <T> safeApiCall(crossinline call: suspend () -> T): NetworkResult<T> =
    try {
        NetworkResult.Success(call())
    } catch (e: SocketTimeoutException) {
        NetworkResult.Error(NetworkError.Timeout(message = e.message ?: "请求超时"))
    } catch (e: IOException) {
        NetworkResult.Error(
            NetworkError.NetworkUnavailable(message = e.message ?: "网络不可用"),
        )
    } catch (e: HttpException) {
        NetworkResult.Error(mapHttpCode(e.code(), e.message() ?: "请求失败"))
    } catch (e: SerializationException) {
        NetworkResult.Error(
            NetworkError.SerializationError(message = e.message ?: "数据解析失败"),
        )
    } catch (e: Exception) {
        NetworkResult.Error(NetworkError.Unknown(message = e.message ?: "未知错误"))
    }

@PublishedApi
internal fun mapHttpCode(
    code: Int,
    message: String,
): NetworkError =
    when (code) {
        401 -> NetworkError.Unauthorized(message = message)
        403 -> NetworkError.Forbidden(message = message)
        404 -> NetworkError.NotFound(message = message)
        in 500..599 -> NetworkError.ServerError(code = code, message = message)
        else -> NetworkError.Unknown(message = message)
    }
