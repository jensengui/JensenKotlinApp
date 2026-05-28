package com.example.jensenkotlinapp.core.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.jensenkotlinapp.core.designsystem.JensenKotlinAppTheme
import com.example.jensenkotlinapp.core.designsystem.tokens.JensenDimens
import com.example.jensenkotlinapp.core.designsystem.tokens.JensenShapes

@Composable
fun JensenCard(
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        shape = JensenShapes.cardShape,
        elevation = CardDefaults.cardElevation(defaultElevation = JensenDimens.cardElevation),
        modifier =
            modifier.then(
                if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier,
            ),
    ) {
        Column(modifier = Modifier.padding(JensenDimens.contentPadding)) {
            content()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun JensenCardPreview() {
    JensenKotlinAppTheme {
        JensenCard {
            androidx.compose.material3.Text("Card content")
        }
    }
}
