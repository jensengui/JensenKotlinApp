package com.example.jensenkotlinapp.core.designsystem.component

import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.jensenkotlinapp.core.designsystem.JensenKotlinAppTheme
import com.example.jensenkotlinapp.core.designsystem.tokens.JensenDimens
import com.example.jensenkotlinapp.core.designsystem.tokens.JensenShapes

@Composable
fun JensenOutlinedButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = JensenShapes.buttonShape,
        modifier = modifier.height(JensenDimens.buttonHeight),
    ) {
        Text(text)
    }
}

@Preview(showBackground = true)
@Composable
private fun JensenOutlinedButtonPreview() {
    JensenKotlinAppTheme {
        JensenOutlinedButton(text = "退出登录", onClick = {})
    }
}
