package com.example.jensenkotlinapp.domain.content

import com.example.jensenkotlinapp.core.common.AppResult

/**
 * 定义内容列表/详情的获取契约。
 *
 * feature 层通过 [GetContentListUseCase] / [GetContentDetailUseCase]
 * 间接依赖此接口，data 层提供具体实现（当前支持 Fake 和 Retrofit
 * 两种模式，由 [ContentDataSourceFactory] 根据 [ContentRemoteMode]
 * 选择）。
 */
interface ContentRepository {
    suspend fun getContentList(query: ContentQuery = ContentQuery()): AppResult<ContentPage>

    suspend fun getContentDetail(id: String): AppResult<ContentItem>
}
