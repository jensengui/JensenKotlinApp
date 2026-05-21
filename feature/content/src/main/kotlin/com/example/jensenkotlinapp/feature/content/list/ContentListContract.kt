package com.example.jensenkotlinapp.feature.content.list

sealed interface ContentListUiState {
    data object Loading : ContentListUiState
    data class Success(val items: List<ContentListItemUiModel>) : ContentListUiState
    data object Empty : ContentListUiState
    data class Error(val message: String) : ContentListUiState
}

data class ContentListItemUiModel(
    val id: String,
    val title: String,
    val summary: String,
)

sealed class ContentListUiAction {
    data class ItemClicked(val id: String) : ContentListUiAction()
    object RetryClicked : ContentListUiAction()
}

sealed class ContentListUiEffect {
    data class NavigateToDetail(val id: String) : ContentListUiEffect()
}
