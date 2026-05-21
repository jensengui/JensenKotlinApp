package com.example.jensenkotlinapp.data.content

import com.example.jensenkotlinapp.core.network.NetworkResult
import com.example.jensenkotlinapp.data.content.dto.ContentDto

internal interface ContentRemoteDataSource {
    suspend fun getContentList(): NetworkResult<List<ContentDto>>
    suspend fun getContentDetail(id: String): NetworkResult<ContentDto>
}
