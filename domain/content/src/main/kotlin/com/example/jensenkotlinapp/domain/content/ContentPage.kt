package com.example.jensenkotlinapp.domain.content

/**
 * 内容列表的单个分页结果。
 *
 * [hasMore] 为 true 时表示存在下一页，由 data 层通过 pageSize+1
 * 策略计算。page 和 pageSize 回传调用方的原始查询参数。
 */
data class ContentPage(
    val items: List<ContentItem>,
    val page: Int,
    val pageSize: Int,
    val hasMore: Boolean,
)
