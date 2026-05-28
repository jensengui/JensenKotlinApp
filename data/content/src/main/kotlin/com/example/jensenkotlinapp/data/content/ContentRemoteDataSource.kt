package com.example.jensenkotlinapp.data.content

import com.example.jensenkotlinapp.core.network.NetworkResult
import com.example.jensenkotlinapp.data.content.dto.ContentDto
import com.example.jensenkotlinapp.domain.content.ContentQuery

internal interface ContentRemoteDataSource {
    suspend fun getContentList(query: ContentQuery): NetworkResult<List<ContentDto>>

    suspend fun getContentDetail(id: String): NetworkResult<ContentDto>
}
