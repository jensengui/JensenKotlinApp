package com.example.jensenkotlinapp.data.content.remote

import com.example.jensenkotlinapp.core.network.NetworkResult
import com.example.jensenkotlinapp.core.network.safeApiCall
import com.example.jensenkotlinapp.data.content.ContentRemoteDataSource
import com.example.jensenkotlinapp.data.content.dto.ContentDto
import com.example.jensenkotlinapp.domain.content.ContentQuery

internal class RetrofitContentRemoteDataSource(
    private val apiService: ContentApiService,
) : ContentRemoteDataSource {
    override suspend fun getContentList(query: ContentQuery): NetworkResult<List<ContentDto>> =
        when (val result = safeApiCall { apiService.getContentList() }) {
            is NetworkResult.Success -> {
                val keyword = query.keyword.trim()
                val filtered =
                    if (keyword.isEmpty()) {
                        result.data.items
                    } else {
                        result.data.items.filter {
                            it.title.contains(keyword, ignoreCase = true) ||
                                it.summary.contains(keyword, ignoreCase = true)
                        }
                    }
                val offset = (query.page - 1) * query.pageSize
                val paged = filtered.drop(offset).take(query.pageSize + 1)
                NetworkResult.Success(paged)
            }
            is NetworkResult.Error -> result
        }

    override suspend fun getContentDetail(id: String): NetworkResult<ContentDto> =
        when (val result = safeApiCall { apiService.getContentDetail(id) }) {
            is NetworkResult.Success -> NetworkResult.Success(result.data.item)
            is NetworkResult.Error -> result
        }
}
