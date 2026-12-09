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
    primary = Midnight800,
    onPrimary = Color.White,
    primaryContainer = Indigo100,
    onPrimaryContainer = Midnight900,
    secondary = Graphite600,
    onSecondary = Color.White,
    secondaryContainer = Stone200,
    onSecondaryContainer = Graphite800,
    tertiary = Indigo500,
    onTertiary = Color.White,
    tertiaryContainer = Indigo50,
    onTertiaryContainer = Midnight900,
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
    surfaceDim = Stone300,
    surfaceBright = Color.White,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color(0xFFFCFBF8),
    surfaceContainerHighest = Stone200,
    surfaceContainerLow = Color.White,
    surfaceContainerLowest = Color.White,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    scrim = Color(0x990C1117),
    inverseSurface = Midnight900,
    inverseOnSurface = Stone100,
    inversePrimary = Indigo200
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFB8C9E8),
    onPrimary = Midnight900,
    primaryContainer = Midnight700,
    onPrimaryContainer = Indigo100,
    secondary = Stone300,
    onSecondary = Midnight900,
    secondaryContainer = Graphite700,
    onSecondaryContainer = Stone200,
    tertiary = Indigo300,
    onTertiary = Midnight900,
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
    surfaceContainer = Graphite800,
    surfaceContainerHigh = Graphite700,
    surfaceContainerHighest = Graphite600,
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
        else -> LightColors
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
