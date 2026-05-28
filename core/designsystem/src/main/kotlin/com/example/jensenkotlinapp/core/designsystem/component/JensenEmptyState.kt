package com.example.jensenkotlinapp.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.jensenkotlinapp.core.designsystem.JensenKotlinAppTheme
import com.example.jensenkotlinapp.core.designsystem.tokens.JensenDimens

@Composable
fun JensenEmptyState(
    title: String = "暂无内容",
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .padding(JensenDimens.sectionSpacingXl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun JensenEmptyStatePreview() {
    JensenKotlinAppTheme {
        JensenEmptyState()
    }
}
