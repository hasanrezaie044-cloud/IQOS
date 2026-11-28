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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.iqoscontroller.ui.theme.*

@Composable
fun DeviceHeroIllustration(batteryPercent: Int?, isConnected: Boolean, animationsEnabled: Boolean = true, modifier: Modifier = Modifier) {
    val glowAlpha = if (isConnected && animationsEnabled) {
        val t = rememberInfiniteTransition(label = "hero-glow")
        val v by t.animateFloat(initialValue = 0.08f, targetValue = 0.19f, animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "glow")
        v
    } else 0.08f

    Box(
        modifier = modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(24.dp))
            .background(Brush.verticalGradient(listOf(Midnight900, Midnight800.copy(alpha = 0.96f), Graphite800))),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val dotColor = Color.White.copy(alpha = 0.055f)
            val step = 28.dp.toPx()
            var x = 0f
            while (x < size.width) {
                var y = 0f
                while (y < size.height) {
                    drawCircle(color = dotColor, radius = 1.1.dp.toPx(), center = Offset(x, y))
                    y += step
                }
                x += step
            }
            drawCircle(
                brush = Brush.radialGradient(colors = listOf(AccentCopperLight.copy(alpha = glowAlpha), Color.Transparent), center = Offset(size.width/2, size.height/2), radius = size.width * 0.46f),
                radius = size.width * 0.46f,
                center = Offset(size.width/2, size.height/2)
            )
        }
        Row(modifier = Modifier.fillMaxSize().padding(20.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier.width(92.dp).height(140.dp).clip(RoundedCornerShape(18.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xFF2A2E36), Color(0xFF1E222A), Color(0xFF343A44)))).padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(modifier = Modifier.width(56.dp).height(8.dp).clip(RoundedCornerShape(4.dp)).background(Color.White.copy(alpha = 0.14f)))
                        Spacer(Modifier.height(12.dp))
                        Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.08f)), contentAlignment = Alignment.Center) {
                            Box(modifier = Modifier.size(20.dp).clip(CircleShape).background(if (isConnected) StatusSuccess else Graphite500))
                        }
                        Spacer(Modifier.height(12.dp))
                        Box(modifier = Modifier.width(40.dp).height(3.dp).clip(RoundedCornerShape(2.dp)).background(Color.White.copy(alpha = 0.18f)))
                    }
                }
                Text("پاکت شارژر", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.62f), fontSize = 10.sp)
            }
            Spacer(Modifier.width(16.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier.width(46.dp).height(140.dp).clip(RoundedCornerShape(22.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xFFEAE6DE), Color(0xFFD6D0C4), Color(0xFFC8C5BE)))).padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(modifier = Modifier.width(6.dp).height(24.dp).clip(RoundedCornerShape(3.dp)).background(Graphite800.copy(alpha = 0.28f)))
                        Spacer(Modifier.height(20.dp))
                        if (batteryPercent != null) {
                            Box(
                                modifier = Modifier.width(28.dp).height(56.dp).clip(RoundedCornerShape(8.dp)).background(Graphite800.copy(alpha = 0.07f)).padding(3.dp),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxWidth().fillMaxHeight(fraction = batteryPercent.coerceIn(0,100)/100f).clip(RoundedCornerShape(6.dp))
                                        .background(when { batteryPercent > 60 -> StatusSuccess; batteryPercent > 25 -> StatusWarning; else -> StatusError })
                                )
                            }
                        }
                    }
                }
                Text("هولدر", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.62f), fontSize = 10.sp)
            }
        }
        if (batteryPercent != null) {
            Box(modifier = Modifier.align(Alignment.TopEnd).padding(14.dp).clip(RoundedCornerShape(20.dp)).background(Color.White.copy(alpha = 0.12f)).padding(horizontal = 10.dp, vertical = 6.dp)) {
                Text("${batteryPercent}٪", color = Color.White, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold))
            }
        }
    }
}

@Composable
fun CircularBatteryGauge(percent: Int?, voltage: String?, label: String, animationsEnabled: Boolean = true, modifier: Modifier = Modifier) {
    val target = (percent?.coerceIn(0,100)?.toFloat() ?: 0f) / 100f
    val animated by animateFloatAsState(targetValue = target, animationSpec = if (animationsEnabled) spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow) else snap(), label = "gauge")
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(92.dp)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 8.dp.toPx()
                drawArc(color = Color(0xFFE6DDD0), startAngle = -90f, sweepAngle = 360f, useCenter = false, style = Stroke(width = stroke, cap = StrokeCap.Round))
                val sweep = 360f * animated
                if (sweep > 0) {
                    drawArc(
                        brush = Brush.sweepGradient(colors = when { (percent ?: 0) > 60 -> listOf(StatusSuccess, Color(0xFF4A8B6A)); (percent ?: 0) > 25 -> listOf(StatusWarning, Color(0xFFC49A4A)); else -> listOf(StatusError, Color(0xFFB85A4A)) }),
                        startAngle = -90f, sweepAngle = sweep, useCenter = false, style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(if (percent != null) "${percent}٪" else "—", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Light, fontSize = 18.sp), color = MaterialTheme.colorScheme.onSurface)
                if (voltage != null) Text(voltage, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun ScanningAnimation(isScanning: Boolean, animationsEnabled: Boolean = true, modifier: Modifier = Modifier) {
    val shouldAnimate = isScanning && animationsEnabled
    val (scale, alpha) = if (shouldAnimate) {
        val inf = rememberInfiniteTransition(label = "scan")
        val s by inf.animateFloat(initialValue = 0.9f, targetValue = 1.14f, animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "s")
        val a by inf.animateFloat(initialValue = 0.25f, targetValue = 0.55f, animationSpec = infiniteRepeatable(tween(1400), RepeatMode.Reverse), label = "a")
        s to a
    } else 0.9f to 0.25f
    Box(modifier = modifier.size(140.dp), contentAlignment = Alignment.Center) {
        if (isScanning) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(color = Indigo400.copy(alpha = alpha * 0.32f), radius = size.minDimension/2 * scale, center = Offset(size.width/2, size.height/2))
                drawCircle(color = Indigo500.copy(alpha = 0.14f), radius = size.minDimension/2 * scale * 1.22f, center = Offset(size.width/2, size.height/2))
            }
        }
        Box(modifier = Modifier.size(72.dp).clip(CircleShape).background(Brush.radialGradient(listOf(Midnight700, Midnight900))), contentAlignment = Alignment.Center) {
            Text("◉", color = Color.White, fontSize = 26.sp)
        }
    }
}

@Composable
fun SignalIndicator(rssi: Int?, modifier: Modifier = Modifier) {
    val level = when { rssi == null -> 0; rssi >= -55 -> 4; rssi >= -67 -> 3; rssi >= -80 -> 2; else -> 1 }
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.Bottom) {
        for (i in 1..4) {
            val h = (6 + i * 4).dp
            Box(modifier = Modifier.width(4.dp).height(h).clip(RoundedCornerShape(2.dp)).background(if (i <= level) Midnight700 else MaterialTheme.colorScheme.outlineVariant))
        }
    }
}
