package com.example.jensenkotlinapp.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.jensenkotlinapp.core.designsystem.JensenKotlinAppTheme
import com.example.jensenkotlinapp.core.designsystem.tokens.JensenDimens
import com.example.jensenkotlinapp.core.designsystem.tokens.JensenShapes

@Composable
fun JensenPrimaryButton(
    text: String,
    onClick: () -> Unit,
    isLoading: Boolean = false,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        shape = JensenShapes.buttonShape,
        modifier = modifier.height(JensenDimens.buttonHeight),
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.dp,
                modifier = Modifier.size(20.dp),
            )
        } else {
            Text(text)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun JensenPrimaryButtonPreview() {
    JensenKotlinAppTheme {
        JensenPrimaryButton(text = "登录", onClick = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun JensenPrimaryButtonLoadingPreview() {
    JensenKotlinAppTheme {
        JensenPrimaryButton(text = "登录", onClick = {}, isLoading = true)
    }
}
