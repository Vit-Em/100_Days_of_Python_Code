package com.flashcards.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.luminance

private val lightColorPalette = lightColorScheme(
    primary = SageAccent, onPrimary = PaperLight,
    primaryContainer = SageCard, onPrimaryContainer = InkLight,
    secondary = SageAccent,
    secondaryContainer = SageButton, onSecondaryContainer = InkLight,
    tertiaryContainer = SageCardBack, onTertiaryContainer = InkLight,
    background = PaperLight, onBackground = InkLight,
    surface = PaperLight, onSurface = InkLight,
    onSurfaceVariant = InkSoftLight,
    outline = SageCardBack, outlineVariant = OutlineVariantDay,
    surfaceVariant = SurfaceHighestDay,
    surfaceContainerLowest = PaperLight, surfaceContainerLow = SurfaceLowDay, surfaceContainer = SurfaceDay,
    surfaceContainerHigh = PaperLight, surfaceContainerHighest = SurfaceHighestDay,
    error = WrongTextLight, onError = PaperLight,
)

private val darkColorPalette = darkColorScheme(
    primary = SageAccentDark, onPrimary = GraphiteDark,
    primaryContainer = PineCard, onPrimaryContainer = MilkDark,
    secondary = SageAccentDark,
    secondaryContainer = OliveButton, onSecondaryContainer = MilkDark,
    tertiaryContainer = PineCardBack, onTertiaryContainer = MilkDark,
    background = GraphiteDark, onBackground = MilkDark,
    surface = SheetDark, onSurface = MilkDark,
    onSurfaceVariant = InkSoftDark,
    outline = OutlineDark, outlineVariant = OutlineVariantDark,
    surfaceVariant = SurfaceHighestDark,
    surfaceContainerLowest = GraphiteDark, surfaceContainerLow = SurfaceLowDark, surfaceContainer = SurfaceDark,
    surfaceContainerHigh = SheetDark, surfaceContainerHighest = SurfaceHighestDark,
    error = WrongTextDark, onError = GraphiteDark,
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

/** The theme is the user's choice, so "night" is read from the colours, not from the system. */
@Composable
@ReadOnlyComposable
fun isNight() = MaterialTheme.colorScheme.background.luminance() < 0.5f

@Composable @ReadOnlyComposable fun appFooter() = if (isNight()) FooterDark else FooterLight
@Composable @ReadOnlyComposable fun answerRight() = if (isNight()) RightDark else RightLight
@Composable @ReadOnlyComposable fun answerWrong() = if (isNight()) WrongDark else WrongLight
@Composable @ReadOnlyComposable fun answerRightText() = if (isNight()) RightTextDark else RightTextLight
@Composable @ReadOnlyComposable fun answerWrongText() = if (isNight()) WrongTextDark else WrongTextLight
