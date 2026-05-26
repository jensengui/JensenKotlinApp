package com.example.jensenkotlinapp.domain.content

data class ContentPage(
    val items: List<ContentItem>,
    val page: Int,
    val pageSize: Int,
    val hasMore: Boolean,
)
