package com.example.iqoscontroller.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

// 6.1 — Both schemes are dark premium to match approved v2 mockups (liquid glass / neon)
// Keeps themeMode toggle functional but both map to dark premium for visual fidelity.

private val LightColors = lightColorScheme(
    primary = NeonCyan,
    onPrimary = Midnight900,
    primaryContainer = Midnight700,
    onPrimaryContainer = Color.White,
    secondary = NeonViolet,
    onSecondary = Color.White,
    secondaryContainer = Midnight800,
    onSecondaryContainer = Color.White,
    tertiary = NeonBlue,
    onTertiary = Color.White,
    tertiaryContainer = Midnight800,
    onTertiaryContainer = Color.White,
    error = StatusError,
    onError = Color.White,
    errorContainer = StatusErrorLight,
    onErrorContainer = Color(0xFF4A1A10),
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceDim = Midnight900,
    surfaceBright = Midnight700,
    surfaceContainer = LightSurface,
    surfaceContainerHigh = LightSurfaceVariant,
    surfaceContainerHighest = LightSurfaceElevated,
    surfaceContainerLow = Midnight900,
    surfaceContainerLowest = Midnight900,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    scrim = Color(0xCC050A1F),
    inverseSurface = Color.White,
    inverseOnSurface = Midnight900,
    inversePrimary = NeonCyan
)

private val DarkColors = darkColorScheme(
    primary = NeonCyan,
    onPrimary = Midnight900,
    primaryContainer = Midnight700,
    onPrimaryContainer = Indigo100,
    secondary = NeonViolet,
    onSecondary = Color.White,
    secondaryContainer = Graphite700,
    onSecondaryContainer = Stone200,
    tertiary = NeonBlue,
    onTertiary = Color.White,
    tertiaryContainer = Midnight800,
    onTertiaryContainer = Indigo100,
    error = Color(0xFFE8A090),
    onError = Color(0xFF3D1208),
    errorContainer = Color(0xFF4A1A10),
    onErrorContainer = StatusErrorLight,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceDim = Midnight900,
    surfaceBright = Graphite600,
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = DarkSurfaceVariant,
    surfaceContainerHighest = DarkSurfaceElevated,
    surfaceContainerLow = Midnight900,
    surfaceContainerLowest = Midnight900,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    scrim = Color(0x99000000),
    inverseSurface = Stone200,
    inverseOnSurface = Midnight900,
    inversePrimary = Midnight800
)

@Composable
fun IQOSTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val ctx = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        }
        darkTheme -> DarkColors
        else -> LightColors // 6.1: light also maps to dark premium per approved mockup
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
