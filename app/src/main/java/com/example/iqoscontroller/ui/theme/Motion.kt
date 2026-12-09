package com.example.iqoscontroller.ui.theme

import androidx.compose.animation.core.*

// 6.2 Premium Motion 2026 — intentional, smooth, mid-range friendly
object MotionTokens {
    val EasingStandard = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
    val EasingEmphasized = CubicBezierEasing(0.4f, 0.0f, 0.2f, 1.0f)
    val EasingDecelerate = CubicBezierEasing(0.0f, 0.0f, 0.0f, 1.0f)

    const val DurationShort = 150
    const val DurationMedium = 240
    const val DurationLong = 380
    const val DurationEntrance = 420

    const val StaggerStep = 80
    const val ChartDuration = 700
    const val CounterDuration = 900

    val SpringGentle = spring<Float>(dampingRatio = 0.82f, stiffness = 320f)
    val SpringBouncy = spring<Float>(dampingRatio = 0.72f, stiffness = 420f)
    val TweenMedium = tween<Float>(durationMillis = DurationMedium, easing = EasingStandard)
    val TweenLong = tween<Float>(durationMillis = DurationLong, easing = EasingEmphasized)
}
