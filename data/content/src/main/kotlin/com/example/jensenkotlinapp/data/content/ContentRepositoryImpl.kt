package com.example.jensenkotlinapp.data.content

import com.example.jensenkotlinapp.core.common.AppResult
import com.example.jensenkotlinapp.core.network.NetworkResult
import com.example.jensenkotlinapp.data.content.local.ContentLocalDataSource
import com.example.jensenkotlinapp.data.content.mapper.toAppError
import com.example.jensenkotlinapp.data.content.mapper.toDomain
import com.example.jensenkotlinapp.data.content.mapper.toEntity
import com.example.jensenkotlinapp.domain.content.ContentItem
import com.example.jensenkotlinapp.domain.content.ContentRepository

internal class ContentRepositoryImpl(
    private val remoteDataSource: ContentRemoteDataSource,
    private val localDataSource: ContentLocalDataSource,
    private val clock: () -> Long = { System.currentTimeMillis() },
) : ContentRepository {

    override suspend fun getContentList(): AppResult<List<ContentItem>> {
        return when (val remoteResult = remoteDataSource.getContentList()) {
            is NetworkResult.Success -> {
                val entities = remoteResult.data.map { it.toEntity(updatedAt = clock()) }
                localDataSource.replaceContents(entities)
                AppResult.Success(remoteResult.data.map { it.toDomain() })
            }
            is NetworkResult.Error -> {
                val cached = localDataSource.getContentList()
                if (cached.isNotEmpty()) {
                    AppResult.Success(cached.map { it.toDomain() })
                } else {
                    AppResult.Error(remoteResult.error.toAppError())
                }
            }
        }
    }

    override suspend fun getContentDetail(id: String): AppResult<ContentItem> {
        return when (val remoteResult = remoteDataSource.getContentDetail(id)) {
            is NetworkResult.Success -> {
                localDataSource.upsertContent(remoteResult.data.toEntity(updatedAt = clock()))
                AppResult.Success(remoteResult.data.toDomain())
            }
            is NetworkResult.Error -> {
                val cached = localDataSource.getContentById(id)
                if (cached != null) {
                    AppResult.Success(cached.toDomain())
                } else {
                    AppResult.Error(remoteResult.error.toAppError())
                }
            }
        }
    }
}
