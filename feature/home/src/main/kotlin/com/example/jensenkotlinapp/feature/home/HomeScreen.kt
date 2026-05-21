package com.example.jensenkotlinapp.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.jensenkotlinapp.core.designsystem.JensenKotlinAppTheme

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onAction: (HomeUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = uiState.title,
            style = MaterialTheme.typography.headlineMedium,
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = uiState.description,
            style = MaterialTheme.typography.bodyLarge,
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { onAction(HomeUiAction.OpenContentClicked) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("查看示例内容")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = { onAction(HomeUiAction.LogoutClicked) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("退出登录")
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    JensenKotlinAppTheme {
        HomeScreen(
            uiState = HomeUiState(),
            onAction = {},
        )
    }
}
