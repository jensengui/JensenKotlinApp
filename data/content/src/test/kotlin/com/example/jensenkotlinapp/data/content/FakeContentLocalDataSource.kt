package com.example.jensenkotlinapp.data.content

import com.example.jensenkotlinapp.core.database.entity.ContentEntity
import com.example.jensenkotlinapp.data.content.local.ContentLocalDataSource

internal class FakeContentLocalDataSource : ContentLocalDataSource {
    private val store = mutableListOf<ContentEntity>()

    override suspend fun getContentList(
        keyword: String,
        limit: Int,
        offset: Int,
    ): List<ContentEntity> {
        val filtered =
            if (keyword.isBlank()) {
                store.toList()
            } else {
                store.filter {
                    it.title.contains(keyword, ignoreCase = true) ||
                        it.summary.contains(keyword, ignoreCase = true) ||
                        it.body.contains(keyword, ignoreCase = true)
                }
            }
        return filtered.drop(offset).take(limit)
    }

    override suspend fun getContentById(id: String): ContentEntity? = store.find { it.id == id }

    override suspend fun upsertContent(entity: ContentEntity) {
        store.removeAll { it.id == entity.id }
        store.add(entity)
    }

    override suspend fun upsertContents(entities: List<ContentEntity>) {
        entities.forEach { entity ->
            store.removeAll { it.id == entity.id }
            store.add(entity)
        }
    }

    override suspend fun replaceContents(entities: List<ContentEntity>) {
        store.clear()
        store.addAll(entities)
    }
}
