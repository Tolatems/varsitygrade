package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldContainerLight,
    onPrimaryContainer = OnEmeraldContainerLight,
    secondary = SlateTealSecondary,
    onSecondary = Color.White,
    secondaryContainer = SageContainerLight,
    onSecondaryContainer = OnSageContainerLight,
    tertiary = ScholarGold,
    onTertiary = Color.White,
    tertiaryContainer = ScholarGoldContainerLight,
    onTertiaryContainer = OnScholarGoldContainerLight,
    background = ParchmentBackground,
    onBackground = InkOnLight,
    surface = ParchmentSurface,
    onSurface = InkOnLight,
    surfaceVariant = ParchmentSurfaceVariant,
    onSurfaceVariant = InkMutedOnLight,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = ParchmentSurfaceLow,
    surfaceContainer = ParchmentSurfaceVariant,
    surfaceContainerHigh = ParchmentSurfaceHigh,
    surfaceContainerHighest = Color(0xFFDCE3DE),
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight,
    error = GradeFColor,
    onError = Color.White,
    errorContainer = GradeFContainer,
    onErrorContainer = Color(0xFF410E0B)
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldPrimaryDark,
    onPrimary = OnEmeraldPrimaryDark,
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = OnEmeraldContainerDark,
    secondary = Color(0xFF9BC6B6),
    onSecondary = Color(0xFF0A3226),
    secondaryContainer = Color(0xFF1E372F),
    onSecondaryContainer = Color(0xFFD3ECE2),
    tertiary = ScholarGoldDark,
    onTertiary = OnScholarGoldDark,
    tertiaryContainer = ScholarGoldContainerDark,
    onTertiaryContainer = OnScholarGoldContainerDark,
    background = ForestBackgroundDark,
    onBackground = InkOnDark,
    surface = ForestSurfaceDark,
    onSurface = InkOnDark,
    surfaceVariant = ForestSurfaceVariantDark,
    onSurfaceVariant = InkMutedOnDark,
    surfaceContainerLowest = Color(0xFF0B100E),
    surfaceContainerLow = ForestSurfaceLowDark,
    surfaceContainer = ForestSurfaceDark,
    surfaceContainerHigh = ForestSurfaceVariantDark,
    surfaceContainerHighest = ForestSurfaceHighDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFF9DEDC)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun VarsityGradeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
