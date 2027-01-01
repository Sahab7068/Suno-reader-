package com.sunokya.reader.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class SunoStatusColors(
    val activeAccent: Color,
    val activeContainer: Color,
    val activeOnContainer: Color,
    val tipAccent: Color,
    val tipContainer: Color,
    val tipOnContainer: Color
)

private val LightStatusColors = SunoStatusColors(
    activeAccent = ActiveGreen,
    activeContainer = ActiveGreenContainer,
    activeOnContainer = ActiveGreenOnContainer,
    tipAccent = TipAmber,
    tipContainer = TipAmberContainer,
    tipOnContainer = TipAmberOnContainer
)

private val DarkStatusColors = SunoStatusColors(
    activeAccent = ActiveGreenDark,
    activeContainer = ActiveGreenContainerDark,
    activeOnContainer = ActiveGreenOnContainerDark,
    tipAccent = TipAmberDark,
    tipContainer = TipAmberContainerDark,
    tipOnContainer = TipAmberOnContainerDark
)

val LocalSunoStatusColors = staticCompositionLocalOf { LightStatusColors }

private val LightColors = lightColorScheme(
    primary = SaffronPrimary,
    onPrimary = SaffronOnPrimary,
    primaryContainer = SaffronContainer,
    onPrimaryContainer = SaffronOnContainer,
    secondary = ActiveGreen,
    onSecondary = Color.White,
    secondaryContainer = ActiveGreenContainer,
    onSecondaryContainer = ActiveGreenOnContainer,
    background = IvoryBackground,
    onBackground = InkOnSurface,
    surface = WarmSurface,
    onSurface = InkOnSurface,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = MutedInk,
    outline = WarmOutline,
    outlineVariant = WarmOutline
)

private val DarkColors = darkColorScheme(
    primary = SaffronPrimaryDark,
    onPrimary = SaffronOnPrimaryDark,
    primaryContainer = SaffronContainerDark,
    onPrimaryContainer = SaffronOnContainerDark,
    secondary = ActiveGreenDark,
    onSecondary = ActiveGreenContainerDark,
    secondaryContainer = ActiveGreenContainerDark,
    onSecondaryContainer = ActiveGreenOnContainerDark,
    background = CharcoalBackground,
    onBackground = CreamOnSurface,
    surface = CharcoalSurface,
    onSurface = CreamOnSurface,
    surfaceVariant = CharcoalSurfaceVariant,
    onSurfaceVariant = MutedCream,
    outline = CharcoalOutline,
    outlineVariant = CharcoalOutline
)

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SunoReaderTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    val statusColors = if (darkTheme) DarkStatusColors else LightStatusColors

    CompositionLocalProvider(LocalSunoStatusColors provides statusColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
