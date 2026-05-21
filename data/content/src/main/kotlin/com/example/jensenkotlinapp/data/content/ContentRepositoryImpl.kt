package com.example.jensenkotlinapp.data.content

import com.example.jensenkotlinapp.core.common.AppResult
import com.example.jensenkotlinapp.core.network.NetworkResult
import com.example.jensenkotlinapp.data.content.mapper.toAppError
import com.example.jensenkotlinapp.data.content.mapper.toDomain
import com.example.jensenkotlinapp.domain.content.ContentItem
import com.example.jensenkotlinapp.domain.content.ContentRepository

internal class ContentRepositoryImpl(
    private val remoteDataSource: ContentRemoteDataSource,
) : ContentRepository {

    override suspend fun getContentList(): AppResult<List<ContentItem>> {
        return when (val result = remoteDataSource.getContentList()) {
            is NetworkResult.Success -> AppResult.Success(result.data.toDomain())
            is NetworkResult.Error -> AppResult.Error(result.error.toAppError())
        }
    }

    override suspend fun getContentDetail(id: String): AppResult<ContentItem> {
        return when (val result = remoteDataSource.getContentDetail(id)) {
            is NetworkResult.Success -> AppResult.Success(result.data.toDomain())
            is NetworkResult.Error -> AppResult.Error(result.error.toAppError())
        }
    }
}
