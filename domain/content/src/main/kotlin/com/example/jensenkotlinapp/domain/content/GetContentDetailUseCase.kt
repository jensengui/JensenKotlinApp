package com.example.jensenkotlinapp.domain.content

import com.example.jensenkotlinapp.core.common.AppResult

/**
 * 获取单条内容详情。
 *
 * 内部委托 [ContentRepository.getContentDetail]，不包含额外业务逻辑。
 * 作为独立 UseCase 存在是为了保持调用链可测试性和一致性。
 */
class GetContentDetailUseCase(
    private val repository: ContentRepository,
) {
    suspend operator fun invoke(id: String): AppResult<ContentItem> = repository.getContentDetail(id)
}
