package com.example.jensenkotlinapp.domain.content

import com.example.jensenkotlinapp.core.common.AppResult

class GetContentListUseCase(
    private val repository: ContentRepository,
) {
    suspend operator fun invoke(query: ContentQuery = ContentQuery()): AppResult<ContentPage> =
        repository.getContentList(query)
}
