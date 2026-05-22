package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Neo-Brutalist Bauhaus Palette Colors
val BrutalBg = Color(0xFFF5F0E8)         // Warm Sand / Beige Canvas
val BrutalBorder = Color(0xFF1A1A1A)     // Ink Black Outline
val BrutalWhite = Color(0xFFFFFFFF)      // Pure White Sheets
val BrutalOffWhite = Color(0xFFEEE9E0)   // Card Grid Container Background
val BrutalYellow = Color(0xFFFFCC00)     // Primary Equal Indicator
val BrutalRed = Color(0xFFE63B2E)        // Secondary Action / Warning Red
val BrutalBlue = Color(0xFF0055FF)       // Tertiary Action / Highlight Blue
val BrutalDarkGrey = Color(0xFF4A4A4A)   // Secondary text contrast

// Mapped legacy variables to prevent compilation breaks
val LabDarkBackground = BrutalBg
val LabDarkSurface = BrutalWhite
val LabDarkSurfaceVariant = BrutalOffWhite
val LabCyan = BrutalBlue
val LabCyanHover = Color(0xFF3377FF)
val LabOrange = BrutalYellow
val LabGrid = Color(0xFFE2DDD4)
val LabTextPrimary = BrutalBorder
val LabTextSecondary = BrutalDarkGrey

// Backward compatibility layers
val Purple80 = BrutalYellow
val PurpleGrey80 = BrutalOffWhite
val Pink80 = BrutalRed

val Purple40 = BrutalBlue
val PurpleGrey40 = BrutalBorder
val Pink40 = BrutalRed
