package com.example.iqoscontroller.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.iqoscontroller.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun DeviceHeroIllustration(
    batteryPercent: Int?,
    isConnected: Boolean,
    animationsEnabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val pulse = if (isConnected && animationsEnabled) {
        val transition = rememberInfiniteTransition(label = "device-hero")
        val glow by transition.animateFloat(
            initialValue = 0.07f,
            targetValue = 0.18f,
            animationSpec = infiniteRepeatable(
                animation = tween(1800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "device-glow"
        )
        glow
    } else {
        0.07f
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(220.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Indigo900.copy(alpha = 0.95f),
                        Indigo800.copy(alpha = 0.9f),
                        Graphite800
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // subtle grid dots
            val dotColor = Color.White.copy(alpha = 0.06f)
            val step = 28.dp.toPx()
            var x = 0f
            while (x < size.width) {
                var y = 0f
                while (y < size.height) {
                    drawCircle(color = dotColor, radius = 1.2.dp.toPx(), center = Offset(x, y))
                    y += step
                }
                x += step
            }
            // soft glow behind device
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(AccentCopperLight.copy(alpha = pulse), Color.Transparent),
                    center = Offset(size.width/2, size.height/2),
                    radius = size.width * 0.45f
                ),
                radius = size.width * 0.45f,
                center = Offset(size.width/2, size.height/2)
            )
        }

        // Device silhouette — premium ILUMA i PRIME stylized
        Row(
            modifier = Modifier.fillMaxSize().padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            // Holder + Charger stylized blocks
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Pocket charger representation
                Box(
                    modifier = Modifier
                        .width(92.dp)
                        .height(140.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF2A2E36), Color(0xFF1E222A), Color(0xFF343A44))
                            )
                        )
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .width(56.dp)
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color.White.copy(alpha = 0.15f))
                        )
                        Spacer(Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.08f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isConnected) StatusSuccess else Graphite500
                                    )
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .width(40.dp)
                                .height(3.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color.White.copy(alpha = 0.2f))
                        )
                    }
                }
                Text(
                    text = "پاکت شارژر",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 10.sp
                )
            }

            Spacer(Modifier.width(16.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(46.dp)
                        .height(140.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFFE8E5E0), Color(0xFFD6D0C4), Color(0xFFC8C5BE))
                            )
                        )
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .width(6.dp)
                                .height(24.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(Graphite800.copy(alpha = 0.3f))
                        )
                        Spacer(Modifier.height(20.dp))
                        if (batteryPercent != null) {
                            Box(
                                modifier = Modifier
                                    .width(28.dp)
                                    .height(56.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Graphite800.copy(alpha = 0.08f))
                                    .padding(3.dp),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .fillMaxHeight(fraction = (batteryPercent.coerceIn(0,100) / 100f))
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(
                                            when {
                                                batteryPercent > 60 -> StatusSuccess
                                                batteryPercent > 25 -> StatusWarning
                                                else -> StatusError
                                            }
                                        )
                                )
                            }
                        }
                    }
                }
                Text(
                    text = "هولدر",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 10.sp
                )
            }
        }

        // battery overlay badge
        if (batteryPercent != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(14.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White.copy(alpha = 0.12f))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "${batteryPercent}٪",
                    color = Color.White,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                )
            }
        }
    }
}

@Composable
fun CircularBatteryGauge(
    percent: Int?,
    voltage: String?,
    label: String,
    animationsEnabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val target = (percent?.coerceIn(0,100)?.toFloat() ?: 0f) / 100f
    val animated by animateFloatAsState(
        targetValue = target,
        animationSpec = if (animationsEnabled) {
            spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessLow)
        } else {
            snap()
        },
        label = "gauge"
    )
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(88.dp)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 8.dp.toPx()
                drawArc(
                    color = Color(0xFFE5DDD2),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
                val sweep = 360f * animated
                if (sweep > 0) {
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = when {
                                (percent ?: 0) > 60 -> listOf(StatusSuccess, Color(0xFF4A8B6A))
                                (percent ?: 0) > 25 -> listOf(StatusWarning, Color(0xFFC49A4A))
                                else -> listOf(StatusError, Color(0xFFB85A4A))
                            }
                        ),
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (percent != null) "${percent}٪" else "—",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Light, fontSize = 18.sp),
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (voltage != null) {
                    Text(
                        text = voltage,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun ScanningAnimation(
    isScanning: Boolean,
    animationsEnabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val shouldAnimate = isScanning && animationsEnabled
    val (scale, alpha) = if (shouldAnimate) {
        val infinite = rememberInfiniteTransition(label = "scan")
        val animatedScale by infinite.animateFloat(
            initialValue = 0.9f,
            targetValue = 1.15f,
            animationSpec = infiniteRepeatable(
                tween(1400, easing = FastOutSlowInEasing),
                RepeatMode.Reverse
            ),
            label = "scale"
        )
        val animatedAlpha by infinite.animateFloat(
            initialValue = 0.25f,
            targetValue = 0.55f,
            animationSpec = infiniteRepeatable(tween(1400), RepeatMode.Reverse),
            label = "alpha"
        )
        animatedScale to animatedAlpha
    } else {
        0.9f to 0.25f
    }
    Box(
        modifier = modifier.size(140.dp),
        contentAlignment = Alignment.Center
    ) {
        if (isScanning) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = Indigo400.copy(alpha = alpha * 0.3f),
                    radius = size.minDimension / 2 * scale,
                    center = Offset(size.width/2, size.height/2)
                )
                drawCircle(
                    color = Indigo500.copy(alpha = 0.15f),
                    radius = size.minDimension / 2 * scale * 1.2f,
                    center = Offset(size.width/2, size.height/2)
                )
            }
        }
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(listOf(Indigo700, Indigo900))
                ),
            contentAlignment = Alignment.Center
        ) {
            // Bluetooth icon stylized
            Text(text = "◉", color = Color.White, fontSize = 28.sp)
        }
    }
}

@Composable
fun SignalIndicator(rssi: Int?, modifier: Modifier = Modifier) {
    val level = when {
        rssi == null -> 0
        rssi >= -55 -> 4
        rssi >= -67 -> 3
        rssi >= -80 -> 2
        else -> 1
    }
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.Bottom) {
        for (i in 1..4) {
            val h = (6 + i * 4).dp
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(h)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        if (i <= level) Indigo600 else MaterialTheme.colorScheme.outlineVariant
                    )
            )
        }
    }
}
