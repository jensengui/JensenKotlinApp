package com.example.jensenkotlinapp.feature.content.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jensenkotlinapp.core.common.AppResult
import com.example.jensenkotlinapp.core.common.ErrorMessageMapper
import com.example.jensenkotlinapp.core.logging.AppLog
import com.example.jensenkotlinapp.core.navigation.AppRoute
import com.example.jensenkotlinapp.domain.content.GetContentDetailUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ContentDetailViewModel
    @Inject
    constructor(
        savedStateHandle: SavedStateHandle,
        private val getContentDetailUseCase: GetContentDetailUseCase,
    ) : ViewModel() {
        private val contentId =
            savedStateHandle
                .get<String>(
                    AppRoute.ContentDetail.ARG_CONTENT_ID,
                ).orEmpty()

        private val _uiState = MutableStateFlow<ContentDetailUiState>(ContentDetailUiState.Loading)
        val uiState: StateFlow<ContentDetailUiState> = _uiState.asStateFlow()

        init {
            loadDetail()
        }

        fun onAction(action: ContentDetailUiAction) {
            when (action) {
                is ContentDetailUiAction.RetryClicked -> loadDetail()
            }
        }

        private fun loadDetail() {
            if (contentId.isBlank()) {
                AppLog.e("Content detail requested with empty id")
                _uiState.value = ContentDetailUiState.Error(message = "无效的内容 ID")
                return
            }

            viewModelScope.launch {
                _uiState.value = ContentDetailUiState.Loading
                AppLog.i("Loading content detail: $contentId")
                when (val result = getContentDetailUseCase(contentId)) {
                    is AppResult.Success -> {
                        val item = result.data
                        AppLog.i("Content detail loaded: ${item.id}")
                        _uiState.value =
                            ContentDetailUiState.Success(
                                item =
                                    ContentDetailUiModel(
                                        title = item.title,
                                        summary = item.summary,
                                        body = item.body,
                                    ),
                            )
                    }
                    is AppResult.Error -> {
                        val userMessage = ErrorMessageMapper.toUserMessage(result.error)
                        AppLog.e("Failed to load content detail: $userMessage")
                        _uiState.value = ContentDetailUiState.Error(message = userMessage)
                    }
                }
            }
        }
    }
