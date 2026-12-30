package com.example.ninora.core.designsystem

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Immutable
data class NinoraExtendedColors(
    val border: Color,
    val success: Color,
    val successContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val info: Color,
    val infoContainer: Color,
    val emergency: Color,
    val emergencyContainer: Color,
    val brandGradientStart: Color,
    val brandGradientEnd: Color
)

private val LightExtendedColors = NinoraExtendedColors(
    border = NinoraBorderLight,
    success = NinoraSuccessGreen,
    successContainer = NinoraSuccessBgLight,
    warning = NinoraWarningAmber,
    warningContainer = NinoraWarningBgLight,
    info = NinoraInfoBlue,
    infoContainer = NinoraInfoBgLight,
    emergency = NinoraEmergencyRed,
    emergencyContainer = NinoraEmergencyBgLight,
    brandGradientStart = NinoraPurpleDeep,
    brandGradientEnd = NinoraPurpleLight
)

private val DarkExtendedColors = NinoraExtendedColors(
    border = NinoraBorderDark,
    success = Color(0xFF7BE09C),
    successContainer = NinoraSuccessBgDark,
    warning = Color(0xFFFFCF7A),
    warningContainer = NinoraWarningBgDark,
    info = Color(0xFFB4C5FF),
    infoContainer = NinoraInfoBgDark,
    emergency = Color(0xFFFF8397),
    emergencyContainer = NinoraEmergencyBgDark,
    brandGradientStart = Color(0xFF120B2B),
    brandGradientEnd = Color(0xFF4D2382)
)

val LocalNinoraColors = staticCompositionLocalOf { LightExtendedColors }

private val NinoraLightColorScheme = lightColorScheme(
    primary = NinoraPurple,
    onPrimary = Color.White,
    primaryContainer = NinoraPurpleContainer,
    onPrimaryContainer = NinoraOnPurpleContainer,
    secondary = NinoraPurpleLight,
    onSecondary = Color.White,
    secondaryContainer = NinoraSurfaceVariantLight,
    onSecondaryContainer = NinoraTextPrimaryLight,
    tertiary = NinoraInfoBlue,
    onTertiary = Color.White,
    background = NinoraBackgroundLight,
    onBackground = NinoraTextPrimaryLight,
    surface = NinoraSurfaceLight,
    onSurface = NinoraTextPrimaryLight,
    surfaceVariant = NinoraSurfaceVariantLight,
    onSurfaceVariant = NinoraTextSecondaryLight,
    outline = NinoraBorderLight,
    outlineVariant = NinoraBorderLight,
    error = NinoraEmergencyRed,
    onError = Color.White,
    errorContainer = NinoraEmergencyBgLight,
    onErrorContainer = NinoraEmergencyRed
)

private val NinoraDarkColorScheme = darkColorScheme(
    primary = NinoraPurpleSoft,
    onPrimary = NinoraPurpleDeep,
    primaryContainer = NinoraPurpleContainerDark,
    onPrimaryContainer = NinoraOnPurpleContainerDark,
    secondary = Color(0xFFBDA0E3),
    onSecondary = NinoraPurpleDeep,
    secondaryContainer = NinoraSurfaceVariantDark,
    onSecondaryContainer = NinoraTextPrimaryDark,
    tertiary = Color(0xFFB4C5FF),
    onTertiary = Color(0xFF10204A),
    background = NinoraBackgroundDark,
    onBackground = NinoraTextPrimaryDark,
    surface = NinoraSurfaceDark,
    onSurface = NinoraTextPrimaryDark,
    surfaceVariant = NinoraSurfaceVariantDark,
    onSurfaceVariant = NinoraTextSecondaryDark,
    outline = NinoraBorderDark,
    outlineVariant = NinoraBorderDark,
    error = Color(0xFFFF8397),
    onError = Color(0xFF4A0716),
    errorContainer = NinoraEmergencyBgDark,
    onErrorContainer = Color(0xFFFFD9DF)
)

object NinoraTheme {
    val spacing: NinoraSpacing
        @Composable get() = LocalNinoraSpacing.current

    val colors: NinoraExtendedColors
        @Composable get() = LocalNinoraColors.current

    val reducedMotion: Boolean
        @Composable get() = LocalReducedMotion.current
}

@Composable
fun NinoraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    fontScaleMultiplier: Float = 1f,
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) NinoraDarkColorScheme else NinoraLightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(
        LocalNinoraSpacing provides NinoraSpacing(),
        LocalNinoraColors provides extendedColors,
        LocalReducedMotion provides reducedMotion
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ninoraTypography(fontScaleMultiplier),
            shapes = NinoraShapes,
            content = content
        )
    }
}
