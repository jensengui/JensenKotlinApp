package com.example.jensenkotlinapp.domain.content

import com.example.jensenkotlinapp.core.common.AppResult

class GetContentDetailUseCase(
    private val repository: ContentRepository,
) {
    suspend operator fun invoke(id: String): AppResult<ContentItem> = repository.getContentDetail(id)
}
