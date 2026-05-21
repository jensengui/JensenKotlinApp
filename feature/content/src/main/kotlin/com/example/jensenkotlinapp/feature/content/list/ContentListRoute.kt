package com.example.jensenkotlinapp.feature.content.list

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.jensenkotlinapp.domain.content.GetContentListUseCase

@Composable
fun ContentListRoute(
    getContentListUseCase: GetContentListUseCase,
    onContentClicked: (String) -> Unit,
    onBack: () -> Unit,
) {
    val viewModel: ContentListViewModel = viewModel(
        factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T =
                ContentListViewModel(getContentListUseCase) as T
        },
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is ContentListUiEffect.NavigateToDetail -> onContentClicked(effect.id)
            }
        }
    }

    ContentListScreen(
        uiState = uiState,
        onAction = viewModel::onAction,
        onBack = onBack,
    )
}
