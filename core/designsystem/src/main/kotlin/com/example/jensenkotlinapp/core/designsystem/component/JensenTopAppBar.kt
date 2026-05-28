package com.example.jensenkotlinapp.core.designsystem.component

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.jensenkotlinapp.core.designsystem.JensenKotlinAppTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JensenTopAppBar(
    title: String,
    showBack: Boolean = false,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {},
    modifier: Modifier = Modifier,
) {
    TopAppBar(
        title = { Text(title) },
        navigationIcon = {
            if (showBack) {
                TextButton(onClick = { onBackClick?.invoke() }) {
                    Text("←")
                }
            }
        },
        actions = actions,
        colors =
            TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
        modifier = modifier,
    )
}

@Preview(showBackground = true)
@Composable
private fun JensenTopAppBarPreview() {
    JensenKotlinAppTheme {
        JensenTopAppBar(title = "页面标题")
    }
}

@Preview(showBackground = true)
@Composable
private fun JensenTopAppBarWithBackPreview() {
    JensenKotlinAppTheme {
        JensenTopAppBar(title = "详情页", showBack = true, onBackClick = {})
    }
}
