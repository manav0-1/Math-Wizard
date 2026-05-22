package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LabColorScheme = lightColorScheme(
    primary = BrutalBorder,
    onPrimary = BrutalWhite,
    secondary = BrutalYellow,
    onSecondary = BrutalBorder,
    tertiary = BrutalBlue,
    onTertiary = BrutalWhite,
    background = BrutalBg,
    onBackground = BrutalBorder,
    surface = BrutalWhite,
    onSurface = BrutalBorder,
    surfaceVariant = BrutalOffWhite,
    onSurfaceVariant = BrutalDarkGrey,
    outline = BrutalBorder
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false, // Strictly enforce Light Brutalist Theme for beautiful contrast
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LabColorScheme,
        typography = Typography,
        content = content
    )
}
