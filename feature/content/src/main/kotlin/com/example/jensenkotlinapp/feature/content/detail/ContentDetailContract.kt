package com.example.jensenkotlinapp.feature.content.detail

sealed interface ContentDetailUiState {
    data object Loading : ContentDetailUiState

    data class Success(
        val item: ContentDetailUiModel,
    ) : ContentDetailUiState

    data class Error(
        val message: String,
    ) : ContentDetailUiState
}

data class ContentDetailUiModel(
    val title: String,
    val summary: String,
    val body: String,
)

sealed class ContentDetailUiAction {
    object RetryClicked : ContentDetailUiAction()
}
