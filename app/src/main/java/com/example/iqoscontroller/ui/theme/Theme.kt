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

private val LightColors = lightColorScheme(
    primary = Indigo800,
    onPrimary = Color.White,
    primaryContainer = Indigo100,
    onPrimaryContainer = Indigo900,
    secondary = Stone600,
    onSecondary = Color.White,
    secondaryContainer = Stone200,
    onSecondaryContainer = Graphite800,
    tertiary = Indigo400,
    onTertiary = Color.White,
    tertiaryContainer = Indigo50,
    onTertiaryContainer = Indigo900,
    error = StatusError,
    onError = Color.White,
    errorContainer = StatusErrorLight,
    onErrorContainer = Color(0xFF6B2A20),
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceDim = Stone200,
    surfaceBright = Color.White,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Stone100,
    surfaceContainerHighest = Stone200,
    surfaceContainerLow = Color.White,
    surfaceContainerLowest = Color.White,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    scrim = Color(0x990F1419),
    inverseSurface = Graphite900,
    inverseOnSurface = Stone100,
    inversePrimary = Indigo200
)

private val DarkColors = darkColorScheme(
    primary = Indigo200,
    onPrimary = Indigo900,
    primaryContainer = Indigo700,
    onPrimaryContainer = Indigo100,
    secondary = Stone400,
    onSecondary = Graphite900,
    secondaryContainer = Graphite700,
    onSecondaryContainer = Stone200,
    tertiary = Indigo300,
    onTertiary = Indigo900,
    tertiaryContainer = Indigo800,
    onTertiaryContainer = Indigo100,
    error = Color(0xFFE8A090),
    onError = Color(0xFF4A1A10),
    errorContainer = Color(0xFF5A2A1A),
    onErrorContainer = Color(0xFFF5E6E3),
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceDim = Graphite900,
    surfaceBright = Graphite700,
    surfaceContainer = Graphite800,
    surfaceContainerHigh = Graphite700,
    surfaceContainerHighest = Graphite600,
    surfaceContainerLow = Graphite800,
    surfaceContainerLowest = Graphite900,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    scrim = Color(0x99000000),
    inverseSurface = Stone100,
    inverseOnSurface = Graphite900,
    inversePrimary = Indigo800
)

@Composable
fun IQOSTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // premium fixed palette, not wallpaper-derived
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val ctx = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
