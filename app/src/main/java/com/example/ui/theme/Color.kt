package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Warm Botanical Wellness — Light Palette
val LinenBackground = Color(0xFFFCF8F5)
val IvorySurface = Color(0xFFFFFFFF)
val BlushPearlSurface = Color(0xFFF8EFEA)
val WarmSandSurface = Color(0xFFF1E6DF)
val EspressoText = Color(0xFF2B2120)
val WarmTaupeText = Color(0xFF72615E)
val SoftHairline = Color(0xFFE7DAD3)
val SoftHairlineSubtle = Color(0xFFF0E5DF)

val TerracottaRose = Color(0xFFC04A5A)
val OnTerracotta = Color(0xFFFFFFFF)
val SoftPetalContainer = Color(0xFFFADEE2)
val OnPetalContainer = Color(0xFF6B1A26)

val DustyApricot = Color(0xFFD07A61)
val OnDustyApricot = Color(0xFFFFFFFF)
val ApricotContainer = Color(0xFFFBE9E2)
val OnApricotContainer = Color(0xFF642C1C)

val MutedSage = Color(0xFF567563)
val OnMutedSage = Color(0xFFFFFFFF)
val SageContainer = Color(0xFFE2ECE5)
val OnSageContainer = Color(0xFF1F3B2B)

val SoftError = Color(0xFFB3261E)
val SoftErrorContainer = Color(0xFFFCE8E6)

// Warm Botanical Wellness — Dark Palette
val PlumEspressoBg = Color(0xFF181213)
val DarkSurface = Color(0xFF221A1B)
val DarkSurfaceHigh = Color(0xFF2D2325)
val DarkSurfaceHighest = Color(0xFF382C2E)
val CreamText = Color(0xFFF6ECE8)
val MutedRoseText = Color(0xFFCBB8B4)
val DarkHairline = Color(0xFF433638)

val CoralRoseDark = Color(0xFFF28B99)
val OnCoralRoseDark = Color(0xFF51121E)
val DeepPetalDark = Color(0xFF5B252E)
val OnDeepPetalDark = Color(0xFFFFD9DE)

val WarmPeachDark = Color(0xFFECAC95)
val OnWarmPeachDark = Color(0xFF4B2113)
val DeepApricotDark = Color(0xFF4F2A1E)
val OnDeepApricotDark = Color(0xFFFFDDD2)

val SoftSageDark = Color(0xFF9BC2AA)
val OnSoftSageDark = Color(0xFF143523)
val DeepSageDark = Color(0xFF233B2C)
val OnDeepSageDark = Color(0xFFD3EAD9)

@Immutable
data class CycleSemanticColors(
    val periodStart: Color,
    val onPeriodStart: Color,
    val periodRange: Color,
    val onPeriodRange: Color,
    val estimatedAccent: Color,
    val estimatedFill: Color,
    val onEstimated: Color,
    val regularBadge: Color,
    val regularBadgeContainer: Color,
    val moderateBadge: Color,
    val moderateBadgeContainer: Color,
    val variableBadge: Color,
    val variableBadgeContainer: Color,
    val todayRing: Color,
    val cardBorder: Color,
    val chartNormalBand: Color,
    val heroGradientTop: Color,
    val heroGradientBottom: Color
)

val LightCycleColors = CycleSemanticColors(
    periodStart = TerracottaRose,
    onPeriodStart = OnTerracotta,
    periodRange = SoftPetalContainer,
    onPeriodRange = OnPetalContainer,
    estimatedAccent = DustyApricot,
    estimatedFill = ApricotContainer,
    onEstimated = OnApricotContainer,
    regularBadge = MutedSage,
    regularBadgeContainer = SageContainer,
    moderateBadge = DustyApricot,
    moderateBadgeContainer = ApricotContainer,
    variableBadge = TerracottaRose,
    variableBadgeContainer = SoftPetalContainer,
    todayRing = MutedSage,
    cardBorder = SoftHairlineSubtle,
    chartNormalBand = SageContainer.copy(alpha = 0.55f),
    heroGradientTop = Color(0xFFFBF0EC),
    heroGradientBottom = Color(0xFFF7E4E5)
)

val DarkCycleColors = CycleSemanticColors(
    periodStart = CoralRoseDark,
    onPeriodStart = OnCoralRoseDark,
    periodRange = DeepPetalDark,
    onPeriodRange = OnDeepPetalDark,
    estimatedAccent = WarmPeachDark,
    estimatedFill = DeepApricotDark,
    onEstimated = OnDeepApricotDark,
    regularBadge = SoftSageDark,
    regularBadgeContainer = DeepSageDark,
    moderateBadge = WarmPeachDark,
    moderateBadgeContainer = DeepApricotDark,
    variableBadge = CoralRoseDark,
    variableBadgeContainer = DeepPetalDark,
    todayRing = SoftSageDark,
    cardBorder = DarkHairline,
    chartNormalBand = DeepSageDark.copy(alpha = 0.5f),
    heroGradientTop = Color(0xFF2B1E21),
    heroGradientBottom = Color(0xFF3A2026)
)

val LocalCycleColors = staticCompositionLocalOf { LightCycleColors }
