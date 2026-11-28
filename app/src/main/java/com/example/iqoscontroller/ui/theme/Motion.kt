package com.example.iqoscontroller.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Motion system — spring physics, natural easing, battery-friendly
object AppMotion {
    // Durations
    const val Short = 180
    const val Medium = 280
    const val Long = 420
    const val ExtraLong = 600

    // Easing — smooth, natural
    val EaseOut = tween<Float>(durationMillis = Medium, easing = androidx.compose.animation.core.FastOutSlowInEasing)
    val EaseInOut = tween<Float>(durationMillis = Medium)

    // Springs — realistic, interruptible
    fun <T> springGentle() = spring<T>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessLow
    )
    fun <T> springSnappy() = spring<T>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMedium
    )
    fun <T> springSmooth() = spring<T>(
        dampingRatio = 0.85f,
        stiffness = Spring.StiffnessMediumLow
    )

    // Battery gauge spring
    fun <T> batterySpring() = spring<T>(
        dampingRatio = 0.75f,
        stiffness = 120f
    )

    // Navigation transitions
    fun navEnterSpring() = spring<Float>(dampingRatio = 0.88f, stiffness = 380f)
    fun navExitTween() = tween<Float>(durationMillis = Short)

    // Calendar month slide
    fun calendarSpring() = spring<Float>(dampingRatio = 0.9f, stiffness = 350f)

    // Toggle spring
    fun toggleSpring() = spring<Float>(dampingRatio = 0.7f, stiffness = 500f)

    // Press feedback
    val PressDepth: Dp = 0.97.dp
}
