package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.dp

private val ColorMixHighLight = androidx.compose.ui.graphics.Color(0xFFECDFD7)
private val ColorMixHighestLight = androidx.compose.ui.graphics.Color(0xFFE6D6CD)

private val LightColorScheme = lightColorScheme(
    primary = TerracottaRose,
    onPrimary = OnTerracotta,
    primaryContainer = SoftPetalContainer,
    onPrimaryContainer = OnPetalContainer,
    secondary = DustyApricot,
    onSecondary = OnDustyApricot,
    secondaryContainer = ApricotContainer,
    onSecondaryContainer = OnApricotContainer,
    tertiary = MutedSage,
    onTertiary = OnMutedSage,
    tertiaryContainer = SageContainer,
    onTertiaryContainer = OnSageContainer,
    background = LinenBackground,
    onBackground = EspressoText,
    surface = IvorySurface,
    onSurface = EspressoText,
    surfaceVariant = BlushPearlSurface,
    onSurfaceVariant = WarmTaupeText,
    surfaceContainerLowest = IvorySurface,
    surfaceContainerLow = BlushPearlSurface,
    surfaceContainer = WarmSandSurface,
    surfaceContainerHigh = ColorMixHighLight,
    surfaceContainerHighest = ColorMixHighestLight,
    outline = SoftHairline,
    outlineVariant = SoftHairlineSubtle,
    error = SoftError,
    errorContainer = SoftErrorContainer
)

private val DarkColorScheme = darkColorScheme(
    primary = CoralRoseDark,
    onPrimary = OnCoralRoseDark,
    primaryContainer = DeepPetalDark,
    onPrimaryContainer = OnDeepPetalDark,
    secondary = WarmPeachDark,
    onSecondary = OnWarmPeachDark,
    secondaryContainer = DeepApricotDark,
    onSecondaryContainer = OnDeepApricotDark,
    tertiary = SoftSageDark,
    onTertiary = OnSoftSageDark,
    tertiaryContainer = DeepSageDark,
    onTertiaryContainer = OnDeepSageDark,
    background = PlumEspressoBg,
    onBackground = CreamText,
    surface = DarkSurface,
    onSurface = CreamText,
    surfaceVariant = DarkSurfaceHigh,
    onSurfaceVariant = MutedRoseText,
    surfaceContainerLowest = PlumEspressoBg,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurfaceHigh,
    surfaceContainerHigh = DarkSurfaceHighest,
    surfaceContainerHighest = androidx.compose.ui.graphics.Color(0xFF433538),
    outline = DarkHairline,
    outlineVariant = androidx.compose.ui.graphics.Color(0xFF352A2C)
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun PeriodCalendarTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val cycleColors = if (darkTheme) DarkCycleColors else LightCycleColors

    CompositionLocalProvider(LocalCycleColors provides cycleColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}

val MaterialTheme.cycleColors: CycleSemanticColors
    @Composable get() = LocalCycleColors.current
