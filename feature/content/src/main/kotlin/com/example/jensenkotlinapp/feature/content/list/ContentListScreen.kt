package com.example.jensenkotlinapp.feature.content.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.example.jensenkotlinapp.core.designsystem.JensenKotlinAppTheme
import com.example.jensenkotlinapp.core.designsystem.component.JensenCard
import com.example.jensenkotlinapp.core.designsystem.component.JensenEmptyState
import com.example.jensenkotlinapp.core.designsystem.component.JensenErrorState
import com.example.jensenkotlinapp.core.designsystem.component.JensenLoadingState
import com.example.jensenkotlinapp.core.designsystem.component.JensenScaffold
import com.example.jensenkotlinapp.core.designsystem.tokens.JensenDimens

@Composable
fun ContentListScreen(
    uiState: ContentListUiState,
    onAction: (ContentListUiAction) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    JensenScaffold(
        title = "示例内容",
        showBack = true,
        onBackClick = onBack,
        modifier = modifier,
    ) { paddingValues ->
        when (val state = uiState) {
            is ContentListUiState.Loading -> {
                JensenLoadingState(
                    modifier = Modifier.padding(paddingValues),
                )
            }

            is ContentListUiState.Empty -> {
                JensenEmptyState(
                    modifier = Modifier.padding(paddingValues),
                )
            }

            is ContentListUiState.Success -> {
                LazyColumn(
                    modifier = Modifier
                        .padding(paddingValues)
                        .padding(
                            horizontal = JensenDimens.screenHorizontalPadding,
                            vertical = JensenDimens.itemSpacingMedium,
                        ),
                    verticalArrangement = Arrangement.spacedBy(JensenDimens.itemSpacingMedium),
                ) {
                    items(state.items, key = { it.id }) { item ->
                        ContentListItem(
                            item = item,
                            onClick = { onAction(ContentListUiAction.ItemClicked(item.id)) },
                        )
                    }
                }
            }

            is ContentListUiState.Error -> {
                JensenErrorState(
                    message = state.message,
                    onRetry = { onAction(ContentListUiAction.RetryClicked) },
                    modifier = Modifier.padding(paddingValues),
                )
            }
        }
    }
}

@Composable
private fun ContentListItem(
    item: ContentListItemUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    JensenCard(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
    ) {
        Text(
            text = item.title,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(JensenDimens.itemSpacingSmall))
        Text(
            text = item.summary,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ContentListScreenPreview() {
    JensenKotlinAppTheme {
        ContentListScreen(
            uiState = ContentListUiState.Success(
                items = listOf(
                    ContentListItemUiModel("1", "Android 架构概览", "Jetpack 推荐架构"),
                    ContentListItemUiModel("2", "Kotlin 协程", "异步编程新范式"),
                ),
            ),
            onAction = {},
            onBack = {},
        )
    }
}
