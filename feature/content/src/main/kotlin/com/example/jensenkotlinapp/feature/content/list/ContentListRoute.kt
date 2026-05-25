package com.example.jensenkotlinapp.feature.content.list

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun ContentListRoute(
    onContentClicked: (String) -> Unit,
    onBack: () -> Unit,
) {
    val viewModel: ContentListViewModel = hiltViewModel()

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
