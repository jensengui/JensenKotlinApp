package com.example.jensenkotlinapp.domain.content

import com.example.jensenkotlinapp.core.common.AppResult

interface ContentRepository {
    suspend fun getContentList(): AppResult<List<ContentItem>>
    suspend fun getContentDetail(id: String): AppResult<ContentItem>
}
