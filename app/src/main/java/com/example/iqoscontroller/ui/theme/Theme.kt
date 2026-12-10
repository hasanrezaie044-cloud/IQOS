package com.example.iqoscontroller.ui.theme

import android.content.Context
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

private fun accentColorFromPrefs(context: Context): Color {
    val prefs = context.getSharedPreferences("iqos_app_settings", Context.MODE_PRIVATE)
    val v = prefs.getString("accent_color", "blue") ?: "blue"
    val hex = when (v) {
        "indigo" -> "#6366F1"
        "blue" -> "#3B82F6"
        "teal" -> "#06B6D4"
        "electric" -> "#38BDF8"
        else -> "#3B82F6"
    }
    return try { Color(android.graphics.Color.parseColor(hex)) } catch (_: Exception) { Color(0xFF3B82F6) }
}

private fun lightColorsWithAccent(accent: Color) = lightColorScheme(
    primary = accent,
    onPrimary = Color.White,
    primaryContainer = accent.copy(alpha = 0.15f),
    onPrimaryContainer = Midnight900,
    secondary = accent.copy(alpha = 0.85f),
    onSecondary = Color.White,
    secondaryContainer = Stone200,
    onSecondaryContainer = Graphite800,
    tertiary = accent,
    onTertiary = Color.White,
    tertiaryContainer = accent.copy(alpha = 0.12f),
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
    inversePrimary = accent
)

private fun darkColorsWithAccent(accent: Color) = darkColorScheme(
    primary = accent,
    onPrimary = Color.White,
    primaryContainer = Midnight700,
    onPrimaryContainer = accent.copy(alpha = 0.2f),
    secondary = accent.copy(alpha = 0.9f),
    onSecondary = Midnight900,
    secondaryContainer = Graphite700,
    onSecondaryContainer = Stone200,
    tertiary = accent.copy(alpha = 0.85f),
    onTertiary = Midnight900,
    tertiaryContainer = Midnight800,
    onTertiaryContainer = accent.copy(alpha = 0.15f),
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
    surfaceContainerHigh = Graphite700,
    surfaceContainerHighest = Graphite600,
    surfaceContainerLow = Midnight900,
    surfaceContainerLowest = Midnight900,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    scrim = Color(0x99000000),
    inverseSurface = Stone200,
    inverseOnSurface = Midnight900,
    inversePrimary = accent
)

@Composable
fun IQOSTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    accentColor: Color? = null,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val ctx = LocalContext.current
    val accent = accentColor ?: accentColorFromPrefs(ctx)
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        }
        darkTheme -> darkColorsWithAccent(accent)
        else -> lightColorsWithAccent(accent)
    }
    MaterialTheme(colorScheme = colorScheme, typography = AppTypography, content = content)
}
