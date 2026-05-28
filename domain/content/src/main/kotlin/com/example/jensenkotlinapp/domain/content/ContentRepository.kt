package com.example.jensenkotlinapp.domain.content

import com.example.jensenkotlinapp.core.common.AppResult

interface ContentRepository {
    suspend fun getContentList(query: ContentQuery = ContentQuery()): AppResult<ContentPage>

    suspend fun getContentDetail(id: String): AppResult<ContentItem>
}
