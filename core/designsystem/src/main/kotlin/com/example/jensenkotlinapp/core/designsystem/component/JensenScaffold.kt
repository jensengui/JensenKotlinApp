package com.example.jensenkotlinapp.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.jensenkotlinapp.core.designsystem.JensenKotlinAppTheme

@Composable
fun JensenScaffold(
    title: String,
    showBack: Boolean = false,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    modifier: Modifier = Modifier,
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            JensenTopAppBar(
                title = title,
                showBack = showBack,
                onBackClick = onBackClick,
                actions = actions,
            )
        },
        content = content,
    )
}

@Preview(showBackground = true)
@Composable
private fun JensenScaffoldPreview() {
    JensenKotlinAppTheme {
        JensenScaffold(title = "页面标题") { paddingValues ->
            Box(modifier = Modifier.padding(paddingValues)) {
                Text("Content")
            }
        }
    }
}
