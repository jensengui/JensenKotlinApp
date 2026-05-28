package com.example.jensenkotlinapp.feature.content.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.jensenkotlinapp.core.designsystem.JensenKotlinAppTheme
import com.example.jensenkotlinapp.core.designsystem.component.JensenCard
import com.example.jensenkotlinapp.core.designsystem.component.JensenEmptyState
import com.example.jensenkotlinapp.core.designsystem.component.JensenErrorState
import com.example.jensenkotlinapp.core.designsystem.component.JensenLoadingState
import com.example.jensenkotlinapp.core.designsystem.component.JensenOutlinedButton
import com.example.jensenkotlinapp.core.designsystem.component.JensenScaffold
import com.example.jensenkotlinapp.core.designsystem.component.JensenTextField
import com.example.jensenkotlinapp.core.designsystem.tokens.JensenDimens

@Composable
fun ContentListScreen(
    uiState: ContentListUiState,
    onAction: (ContentListUiAction) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current

    JensenScaffold(
        title = "示例内容",
        showBack = true,
        onBackClick = onBack,
        actions = {
            JensenOutlinedButton(
                text = "刷新",
                onClick = { onAction(ContentListUiAction.Refresh) },
                enabled = !uiState.isRefreshing && !uiState.isInitialLoading,
            )
        },
        modifier = modifier,
    ) { paddingValues ->
        Column(
            modifier =
                Modifier
                    .padding(paddingValues)
                    .fillMaxSize(),
        ) {
            JensenTextField(
                value = uiState.keyword,
                onValueChange = { onAction(ContentListUiAction.SearchKeywordChanged(it)) },
                label = "搜索关键词",
                keyboardType = KeyboardType.Text,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions =
                    KeyboardActions(
                        onSearch = {
                            focusManager.clearFocus()
                            onAction(ContentListUiAction.SearchSubmitted)
                        },
                    ),
                modifier =
                    Modifier.padding(
                        horizontal = JensenDimens.screenHorizontalPadding,
                        vertical = JensenDimens.itemSpacingMedium,
                    ),
            )

            when {
                uiState.isInitialLoading -> {
                    JensenLoadingState(modifier = Modifier.weight(1f))
                }

                uiState.errorMessage != null && uiState.items.isEmpty() -> {
                    JensenErrorState(
                        message = uiState.errorMessage,
                        onRetry = { onAction(ContentListUiAction.RetryClicked) },
                        modifier = Modifier.weight(1f),
                    )
                }

                uiState.isEmpty && !uiState.isInitialLoading -> {
                    JensenEmptyState(modifier = Modifier.weight(1f))
                }

                else -> {
                    LazyColumn(
                        modifier =
                            Modifier
                                .weight(1f)
                                .padding(horizontal = JensenDimens.screenHorizontalPadding),
                        verticalArrangement = Arrangement.spacedBy(JensenDimens.itemSpacingMedium),
                    ) {
                        if (uiState.items.isNotEmpty()) {
                            item {
                                Spacer(modifier = Modifier.height(JensenDimens.itemSpacingSmall))
                            }
                            items(uiState.items, key = { it.id }) { item ->
                                ContentListItem(
                                    item = item,
                                    onClick = { onAction(ContentListUiAction.ItemClicked(item.id)) },
                                )
                            }
                        }

                        item {
                            Column(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = JensenDimens.itemSpacingLarge),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                if (uiState.isLoadingMore) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.height(24.dp),
                                        strokeWidth = 2.dp,
                                    )
                                } else if (uiState.pagingErrorMessage != null) {
                                    Text(
                                        text = uiState.pagingErrorMessage,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                    Spacer(modifier = Modifier.height(JensenDimens.itemSpacingSmall))
                                    JensenOutlinedButton(
                                        text = "重试",
                                        onClick = { onAction(ContentListUiAction.LoadMore) },
                                    )
                                } else if (uiState.hasMore && uiState.items.isNotEmpty()) {
                                    JensenOutlinedButton(
                                        text = "加载更多",
                                        onClick = { onAction(ContentListUiAction.LoadMore) },
                                    )
                                }
                            }
                        }
                    }
                }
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
private fun ContentListScreenWithItemsPreview() {
    JensenKotlinAppTheme {
        ContentListScreen(
            uiState =
                ContentListUiState(
                    items =
                        listOf(
                            ContentListItemUiModel("1", "Android 架构概览", "Jetpack 推荐架构"),
                            ContentListItemUiModel("2", "Kotlin 协程", "异步编程新范式"),
                        ),
                    isInitialLoading = false,
                    hasMore = true,
                ),
            onAction = {},
            onBack = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ContentListScreenLoadingPreview() {
    JensenKotlinAppTheme {
        ContentListScreen(
            uiState = ContentListUiState(isInitialLoading = true),
            onAction = {},
            onBack = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ContentListScreenEmptyPreview() {
    JensenKotlinAppTheme {
        ContentListScreen(
            uiState =
                ContentListUiState(
                    isInitialLoading = false,
                    isEmpty = true,
                ),
            onAction = {},
            onBack = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ContentListScreenErrorPreview() {
    JensenKotlinAppTheme {
        ContentListScreen(
            uiState =
                ContentListUiState(
                    isInitialLoading = false,
                    errorMessage = "网络连接失败",
                ),
            onAction = {},
            onBack = {},
        )
    }
}
