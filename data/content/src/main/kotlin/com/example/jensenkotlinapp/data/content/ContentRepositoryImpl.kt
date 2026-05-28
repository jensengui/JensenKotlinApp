package com.example.jensenkotlinapp.data.content

import com.example.jensenkotlinapp.core.common.AppResult
import com.example.jensenkotlinapp.core.network.NetworkResult
import com.example.jensenkotlinapp.data.content.local.ContentLocalDataSource
import com.example.jensenkotlinapp.data.content.mapper.toAppError
import com.example.jensenkotlinapp.data.content.mapper.toDomain
import com.example.jensenkotlinapp.data.content.mapper.toEntity
import com.example.jensenkotlinapp.domain.content.ContentItem
import com.example.jensenkotlinapp.domain.content.ContentPage
import com.example.jensenkotlinapp.domain.content.ContentQuery
import com.example.jensenkotlinapp.domain.content.ContentRepository

internal class ContentRepositoryImpl(
    private val remoteDataSource: ContentRemoteDataSource,
    private val localDataSource: ContentLocalDataSource,
    private val clock: () -> Long = { System.currentTimeMillis() },
) : ContentRepository {
    override suspend fun getContentList(query: ContentQuery): AppResult<ContentPage> =
        when (val remoteResult = remoteDataSource.getContentList(query)) {
            is NetworkResult.Success -> {
                val pageItems = remoteResult.data.take(query.pageSize)
                val hasMore = remoteResult.data.size > query.pageSize
                val entities = pageItems.map { it.toEntity(updatedAt = clock()) }
                localDataSource.upsertContents(entities)
                AppResult.Success(
                    ContentPage(
                        items = pageItems.map { it.toDomain() },
                        page = query.page,
                        pageSize = query.pageSize,
                        hasMore = hasMore,
                    ),
                )
            }
            is NetworkResult.Error -> {
                val keyword = query.keyword.trim()
                val offset = (query.page - 1) * query.pageSize
                val cached =
                    localDataSource.getContentList(
                        keyword = keyword,
                        limit = query.pageSize + 1,
                        offset = offset,
                    )
                if (cached.isNotEmpty()) {
                    val hasMore = cached.size > query.pageSize
                    val pageItems = cached.take(query.pageSize)
                    AppResult.Success(
                        ContentPage(
                            items = pageItems.map { it.toDomain() },
                            page = query.page,
                            pageSize = query.pageSize,
                            hasMore = hasMore,
                        ),
                    )
                } else {
                    AppResult.Error(remoteResult.error.toAppError())
                }
            }
        }

    override suspend fun getContentDetail(id: String): AppResult<ContentItem> =
        when (val remoteResult = remoteDataSource.getContentDetail(id)) {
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
