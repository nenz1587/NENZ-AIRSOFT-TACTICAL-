package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val NenzDarkColorScheme = darkColorScheme(
    primary = OliveLight,
    onPrimary = PureWhite,
    primaryContainer = OliveDeep,
    onPrimaryContainer = OliveBright,
    secondary = SniperBlue,
    onSecondary = TacticalCharcoal,
    secondaryContainer = SniperDeep,
    onSecondaryContainer = SniperBright,
    tertiary = TacticalAmber,
    onTertiary = TacticalCharcoal,
    tertiaryContainer = TacticalAmberDeep,
    onTertiaryContainer = TacticalAmber,
    background = TacticalCharcoal,
    onBackground = TextPrimary,
    surface = TacticalSurface,
    onSurface = TextPrimary,
    surfaceVariant = TacticalCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = TacticalCharcoal,
    surfaceContainerLow = TacticalSurface,
    surfaceContainer = TacticalCard,
    surfaceContainerHigh = TacticalCardElevated,
    surfaceContainerHighest = TacticalBorder,
    outline = TacticalBorder,
    outlineVariant = TacticalBorderSubtle,
    error = ShoreCrimson,
    onError = PureWhite,
)

private val NenzShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp),
)

@Composable
fun NenzTacticalTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = NenzDarkColorScheme,
        typography = NenzTypography,
        shapes = NenzShapes,
        content = content,
    )
}
