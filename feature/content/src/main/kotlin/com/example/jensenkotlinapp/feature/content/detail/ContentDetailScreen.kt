package com.example.jensenkotlinapp.feature.content.detail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.jensenkotlinapp.core.designsystem.JensenKotlinAppTheme
import com.example.jensenkotlinapp.core.designsystem.component.JensenErrorState
import com.example.jensenkotlinapp.core.designsystem.component.JensenLoadingState
import com.example.jensenkotlinapp.core.designsystem.component.JensenScaffold
import com.example.jensenkotlinapp.core.designsystem.tokens.JensenDimens

@Composable
fun ContentDetailScreen(
    uiState: ContentDetailUiState,
    onAction: (ContentDetailUiAction) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val title =
        when (val state = uiState) {
            is ContentDetailUiState.Success -> state.item.title
            else -> "内容详情"
        }

    JensenScaffold(
        title = title,
        showBack = true,
        onBackClick = onBack,
        modifier = modifier,
    ) { paddingValues ->
        when (val state = uiState) {
            is ContentDetailUiState.Loading -> {
                JensenLoadingState(
                    modifier = Modifier.padding(paddingValues),
                )
            }

            is ContentDetailUiState.Success -> {
                Column(
                    modifier =
                        Modifier
                            .padding(paddingValues)
                            .verticalScroll(rememberScrollState())
                            .padding(JensenDimens.contentPadding),
                ) {
                    Text(
                        text = state.item.title,
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Spacer(modifier = Modifier.height(JensenDimens.itemSpacingMedium))
                    Text(
                        text = state.item.summary,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(JensenDimens.itemSpacingLarge))
                    Text(
                        text = state.item.body,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }

            is ContentDetailUiState.Error -> {
                JensenErrorState(
                    message = state.message,
                    onRetry = { onAction(ContentDetailUiAction.RetryClicked) },
                    modifier = Modifier.padding(paddingValues),
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ContentDetailScreenPreview() {
    JensenKotlinAppTheme {
        ContentDetailScreen(
            uiState =
                ContentDetailUiState.Success(
                    item =
                        ContentDetailUiModel(
                            title = "Android 架构概览",
                            summary = "Jetpack 推荐架构指南",
                            body = "Android Jetpack 提供了一系列库和工具来帮助开发者构建健壮的应用程序。",
                        ),
                ),
            onAction = {},
            onBack = {},
        )
    }
}
