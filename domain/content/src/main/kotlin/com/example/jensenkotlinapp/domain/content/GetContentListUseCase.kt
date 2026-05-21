package com.example.jensenkotlinapp.domain.content

import com.example.jensenkotlinapp.core.common.AppResult

class GetContentListUseCase(
    private val repository: ContentRepository,
) {
    suspend operator fun invoke(): AppResult<List<ContentItem>> = repository.getContentList()
}
