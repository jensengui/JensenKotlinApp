package com.example.jensenkotlinapp.feature.content.detail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.jensenkotlinapp.domain.content.GetContentDetailUseCase

@Composable
fun ContentDetailRoute(
    contentId: String,
    getContentDetailUseCase: GetContentDetailUseCase,
    onBack: () -> Unit,
) {
    val viewModel: ContentDetailViewModel = viewModel(
        factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T =
                ContentDetailViewModel(contentId, getContentDetailUseCase) as T
        },
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ContentDetailScreen(
        uiState = uiState,
        onAction = viewModel::onAction,
        onBack = onBack,
    )
}
