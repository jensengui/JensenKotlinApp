package com.example.jensenkotlinapp.data.content.remote

import com.example.jensenkotlinapp.data.content.dto.ContentDetailResponseDto
import com.example.jensenkotlinapp.data.content.dto.ContentListResponseDto
import retrofit2.http.GET
import retrofit2.http.Path

internal interface ContentApiService {

    @GET("contents")
    suspend fun getContentList(): ContentListResponseDto

    @GET("contents/{id}")
    suspend fun getContentDetail(
        @Path("id") id: String,
    ): ContentDetailResponseDto
}
