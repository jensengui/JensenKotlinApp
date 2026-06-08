package com.example.jensenkotlinapp.data.content.local

import com.example.jensenkotlinapp.core.database.entity.ContentEntity

/**
 * 内容本地数据源接口，基于 Room DAO 提供缓存读写。
 *
 * 由 [RoomContentLocalDataSource] 实现，供 [ContentRepositoryImpl]
 * 在远程请求成功后写入缓存、失败时读取缓存。
 */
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
