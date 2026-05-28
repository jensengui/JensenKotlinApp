package com.example.jensenkotlinapp.feature.content.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jensenkotlinapp.core.common.AppResult
import com.example.jensenkotlinapp.core.common.ErrorMessageMapper
import com.example.jensenkotlinapp.core.logging.AppLog
import com.example.jensenkotlinapp.domain.content.ContentItem
import com.example.jensenkotlinapp.domain.content.ContentQuery
import com.example.jensenkotlinapp.domain.content.GetContentListUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ContentListViewModel
    @Inject
    constructor(
        private val getContentListUseCase: GetContentListUseCase,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(ContentListUiState())
        val uiState: StateFlow<ContentListUiState> = _uiState.asStateFlow()

        private val _effect = Channel<ContentListUiEffect>(Channel.BUFFERED)
        val effect: Flow<ContentListUiEffect> = _effect.receiveAsFlow()

        private var currentPage = 1
        private var appliedKeyword = ""
        private var isLoading = false

        init {
            onAction(ContentListUiAction.LoadInitial)
        }

        fun onAction(action: ContentListUiAction) {
            when (action) {
                is ContentListUiAction.LoadInitial -> loadInitial()
                is ContentListUiAction.Refresh -> refresh()
                is ContentListUiAction.SearchKeywordChanged -> onKeywordChanged(action.keyword)
                is ContentListUiAction.SearchSubmitted -> searchSubmitted()
                is ContentListUiAction.LoadMore -> loadMore()
                is ContentListUiAction.ItemClicked -> onItemClicked(action.id)
                is ContentListUiAction.RetryClicked -> retry()
            }
        }

        private fun onKeywordChanged(keyword: String) {
            _uiState.value = _uiState.value.copy(keyword = keyword)
        }

        private fun searchSubmitted() {
            val keyword = _uiState.value.keyword.trim()
            if (isLoading) return
            appliedKeyword = keyword
            currentPage = 1
            loadPage(
                query = ContentQuery(keyword = keyword, page = 1),
                onStart = {
                    _uiState.value =
                        ContentListUiState(
                            keyword = _uiState.value.keyword,
                            isInitialLoading = false,
                            isRefreshing = true,
                        )
                },
                onSuccess = { page ->
                    _uiState.value =
                        _uiState.value.copy(
                            isInitialLoading = false,
                            isRefreshing = false,
                            isLoadingMore = false,
                            errorMessage = null,
                            pagingErrorMessage = null,
                            items = page.items.toUiModels(),
                            isEmpty = page.items.isEmpty() && page.page == 1,
                            hasMore = page.hasMore,
                        )
                },
                onError = { error ->
                    _uiState.value =
                        _uiState.value.copy(
                            isInitialLoading = false,
                            isRefreshing = false,
                            isLoadingMore = false,
                            errorMessage = error,
                        )
                },
            )
        }

        private fun loadInitial() {
            if (isLoading) return
            currentPage = 1
            appliedKeyword = ""
            loadPage(
                query = ContentQuery(page = 1),
                onStart = {
                    _uiState.value = ContentListUiState(isInitialLoading = true)
                },
                onSuccess = { page ->
                    _uiState.value =
                        ContentListUiState(
                            items = page.items.toUiModels(),
                            isInitialLoading = false,
                            isEmpty = page.items.isEmpty(),
                            hasMore = page.hasMore,
                        )
                },
                onError = { error ->
                    _uiState.value =
                        ContentListUiState(
                            isInitialLoading = false,
                            errorMessage = error,
                        )
                },
            )
        }

        private fun refresh() {
            if (isLoading) return
            currentPage = 1
            loadPage(
                query = ContentQuery(keyword = appliedKeyword, page = 1),
                onStart = {
                    _uiState.value =
                        _uiState.value.copy(
                            isRefreshing = true,
                            pagingErrorMessage = null,
                        )
                },
                onSuccess = { page ->
                    _uiState.value =
                        _uiState.value.copy(
                            isInitialLoading = false,
                            isRefreshing = false,
                            isLoadingMore = false,
                            errorMessage = null,
                            pagingErrorMessage = null,
                            items = page.items.toUiModels(),
                            isEmpty = page.items.isEmpty() && page.page == 1,
                            hasMore = page.hasMore,
                        )
                },
                onError = { error ->
                    _uiState.value =
                        _uiState.value.copy(
                            isInitialLoading = false,
                            isRefreshing = false,
                            isLoadingMore = false,
                            errorMessage = error,
                        )
                },
            )
        }

        private fun loadMore() {
            if (isLoading || !_uiState.value.hasMore) return
            val nextPage = currentPage + 1
            loadPage(
                query = ContentQuery(keyword = appliedKeyword, page = nextPage),
                onStart = {
                    _uiState.value =
                        _uiState.value.copy(
                            isLoadingMore = true,
                            pagingErrorMessage = null,
                        )
                },
                onSuccess = { page ->
                    currentPage = nextPage
                    _uiState.value =
                        _uiState.value.copy(
                            isInitialLoading = false,
                            isRefreshing = false,
                            isLoadingMore = false,
                            errorMessage = null,
                            pagingErrorMessage = null,
                            items = _uiState.value.items + page.items.toUiModels(),
                            hasMore = page.hasMore,
                        )
                },
                onError = { error ->
                    _uiState.value =
                        _uiState.value.copy(
                            isInitialLoading = false,
                            isRefreshing = false,
                            isLoadingMore = false,
                            pagingErrorMessage = error,
                        )
                },
            )
        }

        private fun retry() {
            if (isLoading) return
            loadPage(
                query = ContentQuery(keyword = appliedKeyword, page = currentPage),
                onStart = {
                    _uiState.value =
                        if (_uiState.value.items.isEmpty()) {
                            ContentListUiState(isInitialLoading = true)
                        } else {
                            _uiState.value.copy(
                                isRefreshing = true,
                                errorMessage = null,
                                pagingErrorMessage = null,
                            )
                        }
                },
                onSuccess = { page ->
                    _uiState.value =
                        _uiState.value.copy(
                            isInitialLoading = false,
                            isRefreshing = false,
                            isLoadingMore = false,
                            errorMessage = null,
                            pagingErrorMessage = null,
                            items = page.items.toUiModels(),
                            isEmpty = page.items.isEmpty() && page.page == 1,
                            hasMore = page.hasMore,
                        )
                },
                onError = { error ->
                    _uiState.value =
                        _uiState.value.copy(
                            isInitialLoading = false,
                            isRefreshing = false,
                            isLoadingMore = false,
                            errorMessage = error,
                        )
                },
            )
        }

        private fun loadPage(
            query: ContentQuery,
            onStart: () -> Unit,
            onSuccess: (com.example.jensenkotlinapp.domain.content.ContentPage) -> Unit,
            onError: (String) -> Unit,
        ) {
            isLoading = true
            onStart()
            viewModelScope.launch {
                AppLog.i("Loading content list: keyword=${query.keyword}, page=${query.page}")
                when (val result = getContentListUseCase(query)) {
                    is AppResult.Success -> {
                        AppLog.i("Content list loaded: ${result.data.items.size} items, hasMore=${result.data.hasMore}")
                        onSuccess(result.data)
                    }
                    is AppResult.Error -> {
                        val userMessage = ErrorMessageMapper.toUserMessage(result.error)
                        AppLog.e("Failed to load content list: $userMessage")
                        onError(userMessage)
                    }
                }
                isLoading = false
            }
        }

        private fun onItemClicked(id: String) {
            viewModelScope.launch {
                _effect.send(ContentListUiEffect.NavigateToDetail(id))
            }
        }
    }

private fun List<ContentItem>.toUiModels(): List<ContentListItemUiModel> =
    map { item ->
        ContentListItemUiModel(
            id = item.id,
            title = item.title,
            summary = item.summary,
        )
    }
