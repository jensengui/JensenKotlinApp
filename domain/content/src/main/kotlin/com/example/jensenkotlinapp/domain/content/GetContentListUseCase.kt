package com.example.jensenkotlinapp.domain.content

import com.example.jensenkotlinapp.core.common.AppResult

/**
 * 获取内容分页列表。
 *
 * 内部委托 [ContentRepository.getContentList]，不包含额外业务逻辑。
 * 作为独立 UseCase 存在是为了保持调用链可测试性和一致性。
 */
class GetContentListUseCase(
    private val repository: ContentRepository,
) {
    suspend operator fun invoke(query: ContentQuery = ContentQuery()): AppResult<ContentPage> =
        repository.getContentList(query)
}
