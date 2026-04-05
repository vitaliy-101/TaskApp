package com.example.taskapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = AppGreen,
    onPrimary = AppBlack,
    secondary = AppGreenDark,
    onSecondary = AppWhite,
    background = AppWhite,
    onBackground = AppBlack,
    surface = AppWhite,
    onSurface = AppBlack,
    surfaceVariant = AppGreenLight,
    onSurfaceVariant = AppGray,
    error = androidx.compose.ui.graphics.Color(0xFFB3261E),
    onError = AppWhite
)

private val DarkColorScheme = darkColorScheme(
    primary = AppGreen,
    onPrimary = AppBlack,
    secondary = AppGreenLight,
    onSecondary = AppBlack,
    background = AppBlack,
    onBackground = AppWhite,
    surface = androidx.compose.ui.graphics.Color(0xFF1A1A1A),
    onSurface = AppWhite,
    surfaceVariant = androidx.compose.ui.graphics.Color(0xFF243127),
    onSurfaceVariant = androidx.compose.ui.graphics.Color(0xFFCFCFCF),
    error = androidx.compose.ui.graphics.Color(0xFFF2B8B5),
    onError = AppBlack
)

@Composable
fun TaskAppTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}
