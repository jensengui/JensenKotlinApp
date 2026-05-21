package com.example.jensenkotlinapp.data.content.remote

import com.example.jensenkotlinapp.core.network.NetworkResult
import com.example.jensenkotlinapp.core.network.safeApiCall
import com.example.jensenkotlinapp.data.content.ContentRemoteDataSource
import com.example.jensenkotlinapp.data.content.dto.ContentDto

internal class RetrofitContentRemoteDataSource(
    private val apiService: ContentApiService,
) : ContentRemoteDataSource {

    override suspend fun getContentList(): NetworkResult<List<ContentDto>> {
        return when (val result = safeApiCall { apiService.getContentList() }) {
            is NetworkResult.Success -> NetworkResult.Success(result.data.items)
            is NetworkResult.Error -> result
        }
    }

    override suspend fun getContentDetail(id: String): NetworkResult<ContentDto> {
        return when (val result = safeApiCall { apiService.getContentDetail(id) }) {
            is NetworkResult.Success -> NetworkResult.Success(result.data.item)
            is NetworkResult.Error -> result
        }
    }
}
