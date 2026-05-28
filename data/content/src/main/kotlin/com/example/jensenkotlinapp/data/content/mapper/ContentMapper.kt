package com.example.jensenkotlinapp.data.content.mapper

import com.example.jensenkotlinapp.data.content.dto.ContentDto
import com.example.jensenkotlinapp.domain.content.ContentItem

internal fun ContentDto.toDomain(): ContentItem =
    ContentItem(
        id = id,
        title = title,
        summary = summary,
        body = body,
    )

internal fun List<ContentDto>.toDomain(): List<ContentItem> = map { it.toDomain() }
