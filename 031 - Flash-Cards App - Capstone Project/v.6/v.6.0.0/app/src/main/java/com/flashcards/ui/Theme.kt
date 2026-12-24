package com.flashcards.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val lightColorPalette = lightColorScheme(
    primary = MainColorDark,
    onPrimary = Color.Black,
    secondary = MainColorLight,
    // Selected chips (progress screen): app green instead of Material's default lavender.
    secondaryContainer = MainColorLight,
    onSecondaryContainer = Color.Black,
    background = Color.White,
    onBackground = Color.Black,
    surface = Color.White,
    onSurface = Color.Black,
)

private val darkColorPalette = darkColorScheme(
    primary = MainColorLight,
    onPrimary = Color.Black,
    secondary = MainColorDark,
    secondaryContainer = Color(0xFF3C6E4F), // dark app green (icon outline colour)
    onSecondaryContainer = Color.White,
    background = Color(0xFF121212),
    onBackground = Color(0xFFE6E6E6),
    surface = Color(0xFF1E1E1E),
    onSurface = Color(0xFFE6E6E6),
)

/** Day/Night is the user's choice in Settings (January notes 5c), not the system setting. */
@Composable
fun flashcardsMobileTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) darkColorPalette else lightColorPalette,
        typography = Typography,
        shapes = Shapes,
        content = content,
    )
}
