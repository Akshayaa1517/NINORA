package com.example.ninora.core.designsystem

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class NinoraSpacing(
    val xxs: Dp = 4.dp,
    val xs: Dp = 8.dp,
    val sm: Dp = 12.dp,
    val md: Dp = 16.dp,
    val lg: Dp = 20.dp,
    val xl: Dp = 24.dp,
    val xxl: Dp = 32.dp,
    val screenHorizontal: Dp = 16.dp,
    val cardPadding: Dp = 16.dp,
    val sectionGap: Dp = 16.dp,
    val buttonHeight: Dp = 54.dp,
    val compactButtonHeight: Dp = 48.dp,
    val touchTargetMin: Dp = 48.dp,
    val iconSmall: Dp = 20.dp,
    val iconMedium: Dp = 24.dp,
    val iconLarge: Dp = 32.dp,
    val iconHero: Dp = 44.dp,
    val cardElevation: Dp = 1.dp,
    val bottomBarHeight: Dp = 74.dp,
    val topBarHeight: Dp = 64.dp
)

object NinoraRadii {
    val small: Dp = 10.dp
    val medium: Dp = 14.dp
    val large: Dp = 18.dp
    val xLarge: Dp = 24.dp
    val pill: Dp = 50.dp
}

val LocalNinoraSpacing = staticCompositionLocalOf { NinoraSpacing() }
val LocalReducedMotion = staticCompositionLocalOf { false }
