package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val IOSDarkColorScheme = darkColorScheme(
    primary = IOSBlueDark,
    onPrimary = Color.White,
    primaryContainer = IOSBlueDark.copy(alpha = 0.2f),
    onPrimaryContainer = IOSBlueDark,
    secondary = IOSGrey,
    onSecondary = Color.White,
    background = IOSBackgroundDark,
    surface = IOSCardDark,
    onBackground = IOSTextPrimaryDark,
    onSurface = IOSTextPrimaryDark,
    surfaceVariant = IOSGroupedDark,
    onSurfaceVariant = IOSTextSecondaryDark,
    outline = IOSSeparatorDark,
    error = IOSRed,
    onError = Color.White
)

private val IOSLightColorScheme = lightColorScheme(
    primary = IOSBlue,
    onPrimary = Color.White,
    primaryContainer = IOSBlue.copy(alpha = 0.12f),
    onPrimaryContainer = IOSBlue,
    secondary = IOSGrey,
    onSecondary = Color.White,
    background = IOSBackgroundLight,
    surface = IOSCardLight,
    onBackground = IOSTextPrimaryLight,
    onSurface = IOSTextPrimaryLight,
    surfaceVariant = IOSBackgroundLight,
    onSurfaceVariant = IOSTextSecondaryLight,
    outline = IOSSeparatorLight,
    error = IOSRed,
    onError = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) IOSDarkColorScheme else IOSLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
