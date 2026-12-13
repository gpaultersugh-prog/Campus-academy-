package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = CampusIndigo,
    onPrimary = CampusOnIndigo,
    primaryContainer = CampusIndigoContainer,
    onPrimaryContainer = CampusOnIndigoContainer,
    secondary = CampusGold,
    onSecondary = CampusOnGold,
    secondaryContainer = CampusGoldContainer,
    onSecondaryContainer = CampusOnGoldContainer,
    tertiary = CampusEmerald,
    onTertiary = CampusOnEmerald,
    tertiaryContainer = CampusEmeraldContainer,
    onTertiaryContainer = CampusOnEmeraldContainer,
    background = CampusIvoryBg,
    onBackground = CampusOnSurface,
    surface = CampusSurface,
    onSurface = CampusOnSurface,
    surfaceVariant = CampusSurfaceVariant,
    onSurfaceVariant = CampusOnSurfaceVariant,
    outline = CampusOutline,
    error = CampusError,
    errorContainer = CampusErrorContainer,
    onErrorContainer = CampusOnErrorContainer
)

private val DarkColorScheme = darkColorScheme(
    primary = CampusIndigoDark,
    onPrimary = CampusOnIndigoDark,
    primaryContainer = CampusIndigoContainerDark,
    onPrimaryContainer = CampusOnIndigoContainerDark,
    secondary = CampusGoldDark,
    onSecondary = CampusOnGoldDark,
    secondaryContainer = CampusGoldContainerDark,
    onSecondaryContainer = CampusOnGoldContainerDark,
    tertiary = CampusEmeraldDark,
    onTertiary = CampusOnEmeraldDark,
    tertiaryContainer = CampusEmeraldContainerDark,
    onTertiaryContainer = CampusOnEmeraldContainerDark,
    background = CampusSlateBgDark,
    onBackground = CampusOnSurfaceDark,
    surface = CampusSurfaceDark,
    onSurface = CampusOnSurfaceDark,
    surfaceVariant = CampusSurfaceVariantDark,
    onSurfaceVariant = CampusOnSurfaceVariantDark,
    outline = CampusOutlineDark,
    error = CampusError,
    errorContainer = CampusErrorContainer,
    onErrorContainer = CampusOnErrorContainer
)

val CampusShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun CampusAcademyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = CampusTypography,
        shapes = CampusShapes,
        content = content
    )
}
