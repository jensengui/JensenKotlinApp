package com.example.jensenkotlinapp.data.content.local

import com.example.jensenkotlinapp.core.database.entity.ContentEntity

internal interface ContentLocalDataSource {
    suspend fun getContentList(
        keyword: String,
        limit: Int,
        offset: Int,
    ): List<ContentEntity>

    suspend fun getContentById(id: String): ContentEntity?

    suspend fun upsertContent(entity: ContentEntity)

    suspend fun upsertContents(entities: List<ContentEntity>)

    suspend fun replaceContents(entities: List<ContentEntity>)
}
