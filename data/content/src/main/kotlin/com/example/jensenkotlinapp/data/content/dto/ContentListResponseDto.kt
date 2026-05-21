package com.example.jensenkotlinapp.data.content.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class ContentListResponseDto(
    val items: List<ContentDto>,
)
