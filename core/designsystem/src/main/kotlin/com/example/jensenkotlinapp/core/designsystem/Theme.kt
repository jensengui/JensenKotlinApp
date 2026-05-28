package com.example.jensenkotlinapp.core.designsystem

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
    darkColorScheme(
        primary = Purple80,
        secondary = PurpleGrey80,
        tertiary = Pink80,
    )

private val LightColorScheme =
    lightColorScheme(
        primary = Purple40,
        secondary = PurpleGrey40,
        tertiary = Pink40,
    )

/**
 * Global Compose theme entry point for the application.
 *
 * Wraps [MaterialTheme] with the app's color scheme and typography.
 *
 * When [dynamicColor] is `true` (default) and the device runs Android 12+,
 * the theme extracts colours from the system wallpaper via
 * [dynamicDarkColorScheme] / [dynamicLightColorScheme], giving the UI a
 * personalised look. On older devices, or when [dynamicColor] is `false`,
 * the static [DarkColorScheme] / [LightColorScheme] palettes are used.
 *
 * Reusable design elements such as custom buttons, text fields, dialogs,
 * and top bars should be added in this module (`:core:designsystem`) so
 * that all feature modules can consume them from a single source of truth.
 */
@Composable
fun JensenKotlinAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme =
        when {
            dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                val context = LocalContext.current
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }
            darkTheme -> DarkColorScheme
            else -> LightColorScheme
        }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}
