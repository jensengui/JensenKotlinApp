package com.example.jensenkotlinapp.data.content

import com.example.jensenkotlinapp.core.database.entity.ContentEntity
import com.example.jensenkotlinapp.data.content.local.ContentLocalDataSource

internal class FakeContentLocalDataSource : ContentLocalDataSource {
    private val store = mutableListOf<ContentEntity>()

    override suspend fun getContentList(): List<ContentEntity> = store.toList()

    override suspend fun getContentById(id: String): ContentEntity? = store.find { it.id == id }

    override suspend fun replaceContents(entities: List<ContentEntity>) {
        store.clear()
        store.addAll(entities)
    }

    override suspend fun upsertContent(entity: ContentEntity) {
        store.removeAll { it.id == entity.id }
        store.add(entity)
    }
}
