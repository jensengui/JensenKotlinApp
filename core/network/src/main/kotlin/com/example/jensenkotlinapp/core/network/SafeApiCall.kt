package com.example.jensenkotlinapp.core.network

import java.io.IOException
import java.net.SocketTimeoutException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

suspend inline fun <T> safeApiCall(crossinline call: suspend () -> T): NetworkResult<T> {
    return try {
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
}

@PublishedApi
internal fun mapHttpCode(code: Int, message: String): NetworkError {
    return when (code) {
        401 -> NetworkError.Unauthorized(message = message)
        403 -> NetworkError.Forbidden(message = message)
        404 -> NetworkError.NotFound(message = message)
        in 500..599 -> NetworkError.ServerError(code = code, message = message)
        else -> NetworkError.Unknown(message = message)
    }
}
