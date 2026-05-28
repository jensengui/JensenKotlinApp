package com.example.jensenkotlinapp.data.content.mapper

import com.example.jensenkotlinapp.core.database.entity.ContentEntity
import com.example.jensenkotlinapp.data.content.dto.ContentDto
import com.example.jensenkotlinapp.domain.content.ContentItem

internal fun ContentDto.toEntity(updatedAt: Long): ContentEntity =
    ContentEntity(
        id = id,
        title = title,
        summary = summary,
        body = body,
        updatedAt = updatedAt,
    )

internal fun ContentEntity.toDomain(): ContentItem =
    ContentItem(
        id = id,
        title = title,
        summary = summary,
        body = body,
    )
