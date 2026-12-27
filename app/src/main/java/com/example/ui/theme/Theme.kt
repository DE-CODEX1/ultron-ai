package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val UltronDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = VoidBlack,
    primaryContainer = CyanContainer,
    onPrimaryContainer = ElectricCyan,
    secondary = NeonMagenta,
    onSecondary = VoidBlack,
    secondaryContainer = MagentaContainer,
    onSecondaryContainer = NeonMagenta,
    tertiary = ReactorCrimson,
    onTertiary = VoidBlack,
    tertiaryContainer = CrimsonContainer,
    onTertiaryContainer = ReactorCrimson,
    background = VoidBlack,
    onBackground = TextPrimary,
    surface = DeepObsidian,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = VoidBlack,
    surfaceContainerLow = DeepObsidian,
    surfaceContainer = SurfaceDark,
    surfaceContainerHigh = SurfaceElevated,
    surfaceContainerHighest = SurfaceHighlight,
    outline = CardStroke,
    outlineVariant = DividerSubtle,
    error = ReactorCrimson,
    onError = VoidBlack,
    errorContainer = CrimsonContainer,
    onErrorContainer = ReactorCrimson
)

val UltronShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun UltronTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = UltronDarkColorScheme,
        typography = UltronTypography,
        shapes = UltronShapes,
        content = content
    )
}
