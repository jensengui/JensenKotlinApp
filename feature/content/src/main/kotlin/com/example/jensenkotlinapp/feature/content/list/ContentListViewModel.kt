package com.example.jensenkotlinapp.feature.content.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jensenkotlinapp.core.common.AppResult
import com.example.jensenkotlinapp.core.logging.AppLog
import com.example.jensenkotlinapp.domain.content.ContentItem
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
class ContentListViewModel @Inject constructor(
    private val getContentListUseCase: GetContentListUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow<ContentListUiState>(ContentListUiState.Loading)
    val uiState: StateFlow<ContentListUiState> = _uiState.asStateFlow()

    private val _effect = Channel<ContentListUiEffect>(Channel.BUFFERED)
    val effect: Flow<ContentListUiEffect> = _effect.receiveAsFlow()

    init {
        loadContent()
    }

    fun onAction(action: ContentListUiAction) {
        when (action) {
            is ContentListUiAction.ItemClicked -> onItemClicked(action.id)
            is ContentListUiAction.RetryClicked -> loadContent()
        }
    }

    private fun loadContent() {
        viewModelScope.launch {
            _uiState.value = ContentListUiState.Loading
            AppLog.i("Loading content list")
            when (val result = getContentListUseCase()) {
                is AppResult.Success -> {
                    if (result.data.isEmpty()) {
                        AppLog.i("Content list is empty")
                        _uiState.value = ContentListUiState.Empty
                    } else {
                        AppLog.i("Content list loaded: ${result.data.size} items")
                        _uiState.value = ContentListUiState.Success(
                            items = result.data.toUiModels(),
                        )
                    }
                }
                is AppResult.Error -> {
                    AppLog.e("Failed to load content list: ${result.error.message}")
                    _uiState.value = ContentListUiState.Error(message = result.error.message)
                }
            }
        }
    }

    private fun onItemClicked(id: String) {
        viewModelScope.launch {
            _effect.send(ContentListUiEffect.NavigateToDetail(id))
        }
    }
}

private fun List<ContentItem>.toUiModels(): List<ContentListItemUiModel> = map { item ->
    ContentListItemUiModel(
        id = item.id,
        title = item.title,
        summary = item.summary,
    )
}
