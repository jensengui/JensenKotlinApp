package com.example.jensenkotlinapp.feature.content.list

data class ContentListUiState(
    val keyword: String = "",
    val items: List<ContentListItemUiModel> = emptyList(),
    val isInitialLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val errorMessage: String? = null,
    val pagingErrorMessage: String? = null,
    val isEmpty: Boolean = false,
    val hasMore: Boolean = false,
)

data class ContentListItemUiModel(
    val id: String,
    val title: String,
    val summary: String,
)

sealed class ContentListUiAction {
    data object LoadInitial : ContentListUiAction()

    data object Refresh : ContentListUiAction()

    data class SearchKeywordChanged(
        val keyword: String,
    ) : ContentListUiAction()

    data object SearchSubmitted : ContentListUiAction()

    data object LoadMore : ContentListUiAction()

    data class ItemClicked(
        val id: String,
    ) : ContentListUiAction()

    data object RetryClicked : ContentListUiAction()
}

sealed class ContentListUiEffect {
    data class NavigateToDetail(
        val id: String,
    ) : ContentListUiEffect()
}
