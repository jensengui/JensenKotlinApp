package com.example.jensenkotlinapp.data.content

import com.example.jensenkotlinapp.core.network.NetworkResult
import com.example.jensenkotlinapp.data.content.dto.ContentDto
import com.example.jensenkotlinapp.domain.content.ContentQuery

/**
 * 内容远程数据源接口，返回 [NetworkResult] 而非 [AppResult]。
 *
 * 由 [RetrofitContentRemoteDataSource] 和 [FakeContentRemoteDataSource]
 * 分别实现，供 [ContentRepositoryImpl] 注入后作为 primary source。
 */
internal interface ContentRemoteDataSource {
    suspend fun getContentList(query: ContentQuery): NetworkResult<List<ContentDto>>

    suspend fun getContentDetail(id: String): NetworkResult<ContentDto>
}
