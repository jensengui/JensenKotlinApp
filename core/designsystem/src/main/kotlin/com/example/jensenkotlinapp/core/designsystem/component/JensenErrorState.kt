package com.example.jensenkotlinapp.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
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
fun JensenErrorState(
    message: String,
    onRetry: (() -> Unit)? = null,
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
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error,
        )
        if (onRetry != null) {
            Spacer(modifier = Modifier.height(JensenDimens.itemSpacingLarge))
            JensenPrimaryButton(
                text = "重试",
                onClick = onRetry,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun JensenErrorStatePreview() {
    JensenKotlinAppTheme {
        JensenErrorState(
            message = "加载失败，请稍后重试",
            onRetry = {},
        )
    }
}
