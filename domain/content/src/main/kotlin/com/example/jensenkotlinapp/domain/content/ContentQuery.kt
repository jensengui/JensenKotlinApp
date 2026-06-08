package com.example.jensenkotlinapp.domain.content

/**
 * 内容列表的查询参数，支持关键词搜索和分页。
 *
 * 默认值：keyword 为空（全量），page=1，pageSize=20。
 * 由 feature 层构造，经 UseCase 传入 Repository。
 */
data class ContentQuery(
    val keyword: String = "",
    val page: Int = 1,
    val pageSize: Int = 20,
)
