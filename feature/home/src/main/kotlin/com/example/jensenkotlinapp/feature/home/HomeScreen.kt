package com.example.jensenkotlinapp.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.jensenkotlinapp.core.designsystem.JensenKotlinAppTheme
import com.example.jensenkotlinapp.core.designsystem.component.JensenOutlinedButton
import com.example.jensenkotlinapp.core.designsystem.component.JensenPrimaryButton
import com.example.jensenkotlinapp.core.designsystem.component.JensenScaffold
import com.example.jensenkotlinapp.core.designsystem.tokens.JensenDimens

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onAction: (HomeUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    JensenScaffold(
        title = uiState.title,
        modifier = modifier,
    ) { paddingValues ->
        Column(
            modifier =
                Modifier
                    .padding(paddingValues)
                    .padding(horizontal = JensenDimens.screenHorizontalPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = uiState.title,
                style = MaterialTheme.typography.headlineMedium,
            )

            Spacer(modifier = Modifier.height(JensenDimens.itemSpacingLarge))

            Text(
                text = uiState.description,
                style = MaterialTheme.typography.bodyLarge,
            )

            Spacer(modifier = Modifier.height(JensenDimens.sectionSpacing))

            JensenPrimaryButton(
                text = "查看示例内容",
                onClick = { onAction(HomeUiAction.OpenContentClicked) },
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(JensenDimens.itemSpacingMedium))

            JensenOutlinedButton(
                text = "退出登录",
                onClick = { onAction(HomeUiAction.LogoutClicked) },
                modifier = Modifier.fillMaxWidth(),
            )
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
