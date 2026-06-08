package com.example.jensenkotlinapp.data.content.remote

import com.example.jensenkotlinapp.data.content.dto.ContentDetailResponseDto
import com.example.jensenkotlinapp.data.content.dto.ContentListResponseDto
import retrofit2.http.GET
import retrofit2.http.Path

/**
 * 内容模块的 Retrofit API 接口定义。
 *
 * 当前未对接真实公网 API，端点 (contents, contents/{id}) 为示例路径。
 * 方法返回 DTO 类型，由 [RetrofitContentRemoteDataSource] 调用
 * 并通过 [safeApiCall] 包装后转换为 [NetworkResult]。
 */
internal interface ContentApiService {
    @GET("contents")
    suspend fun getContentList(): ContentListResponseDto

    @GET("contents/{id}")
    suspend fun getContentDetail(
        @Path("id") id: String,
    ): ContentDetailResponseDto
}
