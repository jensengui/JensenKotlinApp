package com.example.jensenkotlinapp.domain.content

/**
 * 单条内容的领域模型，由 data 层 Mapper 从 DTO/Entity 转换而来。
 *
 * feature 层通过 UiState 消费此模型，不应直接接触 DTO 或 Entity。
 */
data class ContentItem(
    val id: String,
    val title: String,
    val summary: String,
    val body: String,
)
