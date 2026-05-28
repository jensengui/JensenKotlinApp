package com.example.jensenkotlinapp.data.content.local

import com.example.jensenkotlinapp.core.database.dao.ContentDao
import com.example.jensenkotlinapp.core.database.entity.ContentEntity

internal class RoomContentLocalDataSource(
    private val contentDao: ContentDao,
) : ContentLocalDataSource {
    override suspend fun getContentList(
        keyword: String,
        limit: Int,
        offset: Int,
    ): List<ContentEntity> = contentDao.getContentListPaged(keyword = keyword, limit = limit, offset = offset)

    override suspend fun getContentById(id: String): ContentEntity? = contentDao.getContentById(id)

    override suspend fun upsertContent(entity: ContentEntity) {
        contentDao.upsertContent(entity)
    }

    override suspend fun upsertContents(entities: List<ContentEntity>) {
        contentDao.upsertContents(entities)
    }

    override suspend fun replaceContents(entities: List<ContentEntity>) {
        contentDao.clearContents()
        contentDao.upsertContents(entities)
    }
}
