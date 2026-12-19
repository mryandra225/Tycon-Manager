package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val TrukLightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = EmeraldOnPrimary,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = EmeraldOnContainer,
    secondary = CanterAmber,
    onSecondary = CanterOnAmber,
    secondaryContainer = CanterContainer,
    onSecondaryContainer = CanterOnContainer,
    tertiary = SambalRed,
    onTertiary = SambalOnRed,
    tertiaryContainer = SambalContainer,
    onTertiaryContainer = SambalOnContainer,
    background = WarmPaperBg,
    onBackground = ForestInk,
    surface = WarmSurface,
    onSurface = ForestInk,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = ForestInkMuted,
    surfaceContainerLowest = WarmSurface,
    surfaceContainerLow = WarmPaperBg,
    surfaceContainer = WarmSurfaceVariant,
    surfaceContainerHigh = WarmSurfaceHighest,
    surfaceContainerHighest = OutlineSoft,
    outline = OutlineStone,
    outlineVariant = OutlineSoft,
    error = SambalRed,
    onError = SambalOnRed,
    errorContainer = SambalContainer,
    onErrorContainer = SambalOnContainer,
)

private val TrukDarkColorScheme = darkColorScheme(
    primary = DarkEmeraldPrimary,
    onPrimary = DarkEmeraldOnPrimary,
    primaryContainer = DarkEmeraldContainer,
    onPrimaryContainer = DarkEmeraldOnContainer,
    secondary = DarkAmber,
    onSecondary = CanterOnContainer,
    secondaryContainer = DarkAmberContainer,
    onSecondaryContainer = DarkAmberOnContainer,
    tertiary = SambalContainer,
    onTertiary = SambalOnContainer,
    tertiaryContainer = SambalRed,
    onTertiaryContainer = SambalContainer,
    background = AsphaltBg,
    onBackground = DarkPaperInk,
    surface = AsphaltSurface,
    onSurface = DarkPaperInk,
    surfaceVariant = AsphaltSurfaceVariant,
    onSurfaceVariant = DarkPaperMuted,
    surfaceContainerLowest = AsphaltBg,
    surfaceContainerLow = AsphaltSurface,
    surfaceContainer = AsphaltSurfaceVariant,
    surfaceContainerHigh = AsphaltSurfaceHighest,
    surfaceContainerHighest = DarkOutline,
    outline = DarkOutline,
    outlineVariant = AsphaltSurfaceHighest,
    error = SambalContainer,
    onError = SambalOnContainer,
    errorContainer = SambalRed,
    onErrorContainer = SambalContainer,
)

private val TrukShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun TrukNusantaraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) TrukDarkColorScheme else TrukLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = TrukTypography,
        shapes = TrukShapes,
        content = content,
    )
}
