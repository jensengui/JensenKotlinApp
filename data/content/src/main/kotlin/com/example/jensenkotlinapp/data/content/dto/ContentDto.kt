package com.example.jensenkotlinapp.data.content.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class ContentDto(
    val id: String,
    val title: String,
    val summary: String,
    val body: String,
)
