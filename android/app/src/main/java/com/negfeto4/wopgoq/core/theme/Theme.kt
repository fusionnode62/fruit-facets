package com.negfeto4.wopgoq.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val FacetColorScheme = darkColorScheme(
    primary = RoyalGold,
    onPrimary = LacquerBlack,
    primaryContainer = TableWood,
    onPrimaryContainer = PaleGold,
    secondary = PaleGold,
    onSecondary = LacquerBlack,
    secondaryContainer = SurfaceRaised,
    onSecondaryContainer = PaleGold,
    tertiary = LampAzure,
    onTertiary = LacquerBlack,
    background = LacquerBlack,
    onBackground = TextPrimary,
    surface = SurfaceBrass,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceRaised,
    onSurfaceVariant = TextSecondary,
    outline = TextMuted,
    outlineVariant = DeadFuse,
    error = FuseRed,
    onError = TextPrimary
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FacetColorScheme,
        typography = AppTypography,
        content = content
    )
}
