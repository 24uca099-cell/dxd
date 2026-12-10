package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CarRacingDarkColorScheme = darkColorScheme(
    primary = NeonRed,
    onPrimary = PureWhite,
    primaryContainer = NeonRedDeep,
    onPrimaryContainer = PureWhite,
    secondary = ElectricBlue,
    onSecondary = ObsidianVoid,
    secondaryContainer = ElevatedCarbon,
    onSecondaryContainer = ElectricBlue,
    tertiary = RacingOrange,
    onTertiary = ObsidianVoid,
    background = ObsidianVoid,
    onBackground = PureWhite,
    surface = CarbonSurface,
    onSurface = PureWhite,
    surfaceVariant = ElevatedCarbon,
    onSurfaceVariant = CoolSilver,
    outline = GlassBorder,
    outlineVariant = MutedSlate,
)

private val CarRacingShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
)

@Composable
fun CarRacingTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = CarRacingDarkColorScheme,
        typography = CarRacingTypography,
        shapes = CarRacingShapes,
        content = content,
    )
}
