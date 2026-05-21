package com.example.jensenkotlinapp.data.content.local

import com.example.jensenkotlinapp.core.database.dao.ContentDao
import com.example.jensenkotlinapp.core.database.entity.ContentEntity

internal class RoomContentLocalDataSource(
    private val contentDao: ContentDao,
) : ContentLocalDataSource {

    override suspend fun getContentList(): List<ContentEntity> = contentDao.getContentList()

    override suspend fun getContentById(id: String): ContentEntity? = contentDao.getContentById(id)

    override suspend fun replaceContents(entities: List<ContentEntity>) {
        contentDao.clearContents()
        contentDao.upsertContents(entities)
    }

    override suspend fun upsertContent(entity: ContentEntity) {
        contentDao.upsertContent(entity)
    }
}
