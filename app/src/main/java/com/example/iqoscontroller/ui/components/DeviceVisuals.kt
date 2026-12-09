package com.example.iqoscontroller.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
fun DeviceHeroIllustration(
    batteryPercent: Int?,
    isConnected: Boolean,
    isHolderExtracted: Boolean = false,
    onHolderClick: (() -> Unit)? = null,
    animationsEnabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val glowAlpha = if (isConnected && animationsEnabled) {
        val t = rememberInfiniteTransition(label = "hero-glow")
        val v by t.animateFloat(initialValue = 0.08f, targetValue = 0.22f, animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "glow")
        v
    } else 0.08f

    // Animated holder offset when extracted
    val holderOffset by animateFloatAsState(
        targetValue = if (isHolderExtracted) -28f else 0f,
        animationSpec = if (animationsEnabled) spring(dampingRatio = 0.72f, stiffness = 180f) else snap(),
        label = "holder-slide"
    )
    val holderRotation by animateFloatAsState(
        targetValue = if (isHolderExtracted) -2f else 0f,
        animationSpec = if (animationsEnabled) spring(dampingRatio = 0.8f, stiffness = 220f) else snap(),
        label = "holder-rot"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(240.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF0A1430), Color(0xFF0F1B33), Color(0xFF0C1117)))),
        contentAlignment = Alignment.Center
    ) {
        // Background premium text watermark
        Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Column {
                Text("IQOS", color = Color.White.copy(alpha = 0.95f), style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = 2.sp, fontSize = 22.sp))
                Text("ILUMA", color = Color.White.copy(alpha = 0.92f), style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Light, letterSpacing = 6.sp, fontSize = 20.sp))
                Spacer(Modifier.height(4.dp))
                Text("A CLEANER\nBRIGHTER TOMORROW", color = Color.White.copy(alpha = 0.45f), style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, letterSpacing = 1.2.sp, lineHeight = 9.sp))
            }
        }
        Canvas(modifier = Modifier.fillMaxSize()) {
            val dotColor = Color.White.copy(alpha = 0.04f)
            val step = 32.dp.toPx()
            var x = 0f
            while (x < size.width) {
                var y = 0f
                while (y < size.height) { drawCircle(color = dotColor, radius = 0.9.dp.toPx(), center = Offset(x, y)); y += step }
                x += step
            }
            drawCircle(
                brush = Brush.radialGradient(colors = listOf(AccentCopperLight.copy(alpha = glowAlpha), Color.Transparent), center = Offset(size.width * 0.42f, size.height * 0.52f), radius = size.width * 0.5f),
                radius = size.width * 0.5f, center = Offset(size.width * 0.42f, size.height * 0.52f)
            )
            // bottom reflection
            drawOval(color = Color.White.copy(alpha = 0.06f), topLeft = Offset(size.width * 0.15f, size.height * 0.88f), size = androidx.compose.ui.geometry.Size(size.width * 0.7f, 18.dp.toPx()))
        }

        // Persian tagline on right (like screenshot)
        Box(modifier = Modifier.fillMaxSize().padding(14.dp)) {
            Column(modifier = Modifier.align(Alignment.CenterEnd), horizontalAlignment = Alignment.End) {
                Text("همیشه", color = Color.White, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 18.sp))
                Text("در کنار شما", color = Color.White, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Light, fontSize = 18.sp))
                Spacer(Modifier.height(4.dp))
                Text("تجربه‌ای متفاوت", color = Color.White.copy(alpha = 0.6f), style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp))
                Text("با IQOS ILUMA", color = Color.White.copy(alpha = 0.6f), style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp))
            }
        }

        // Device composition — pocket + holder with accurate fabric
        Row(modifier = Modifier.fillMaxSize().padding(top = 48.dp, start = 18.dp, end = 18.dp, bottom = 14.dp), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.Center) {
            // Pocket charger — fabric side accurate to photo
            Box(modifier = Modifier.width(108.dp).height(162.dp).clip(RoundedCornerShape(20.dp)).background(Brush.verticalGradient(listOf(Color(0xFF0F1B33), Color(0xFF0A1525)))), contentAlignment = Alignment.Center) {
                // Fabric panel
                Box(modifier = Modifier.fillMaxSize().padding(start = 52.dp).clip(RoundedCornerShape(topEnd = 20.dp, bottomEnd = 20.dp)).background(Color(0xFF162236))) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // woven fabric weave
                        val weave = Color.White.copy(alpha = 0.07f)
                        val step = 4.dp.toPx()
                        var y = 0f
                        while (y < size.height) { drawLine(weave, Offset(0f, y), Offset(size.width, y + step * 0.5f), strokeWidth = 0.6.dp.toPx()); y += step }
                    }
                    // IQOS deboss
                    Box(modifier = Modifier.align(Alignment.Center)) {
                        Text("IQOS", color = Color.White.copy(alpha = 0.18f), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 3.sp, fontSize = 9.sp), modifier = Modifier.align(Alignment.Center))
                    }
                }
                // metallic edge
                Box(modifier = Modifier.align(Alignment.CenterStart).padding(start = 6.dp).width(2.dp).fillMaxHeight(0.92f).clip(RoundedCornerShape(1.dp)).background(Color.White.copy(alpha = 0.08f)))
                // status dot inside pocket top
                Box(modifier = Modifier.align(Alignment.TopCenter).padding(top = 10.dp).size(10.dp).clip(CircleShape).background(if (isConnected) StatusSuccess else Graphite500))
            }

            Spacer(Modifier.width(10.dp))

            // Holder — animates out/in
            Box(
                modifier = Modifier
                    .offset(y = holderOffset.dp)
                    .width(48.dp).height(164.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFF1A3A5F), Color(0xFF0F2A4A), Color(0xFF0D1E3A))))
                    .clickable(enabled = onHolderClick != null) { onHolderClick?.invoke() },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxSize().padding(vertical = 12.dp)) {
                    // top cap
                    Box(modifier = Modifier.width(22.dp).height(6.dp).clip(RoundedCornerShape(3.dp)).background(Color.White.copy(alpha = 0.12f)))
                    Spacer(Modifier.weight(1f))
                    // oval button
                    Box(modifier = Modifier.width(14.dp).height(22.dp).clip(RoundedCornerShape(7.dp)).background(Color(0xFF0A1A33).copy(alpha = 0.9f)).padding(2.dp), contentAlignment = Alignment.Center) {
                        Box(modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(5.dp)).background(Color.White.copy(alpha = if (isHolderExtracted) 0.9f else 0.0f)))
                    }
                    Spacer(Modifier.weight(1f))
                    // bottom
                    Text("IQOS", color = Color.White.copy(alpha = 0.15f), style = MaterialTheme.typography.labelSmall.copy(fontSize = 6.sp, letterSpacing = 2.sp))
                }
                // holder glow when extracted
                if (isHolderExtracted) {
                    Box(modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(26.dp)).background(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.08f), Color.Transparent))))
                }
            }
        }

        if (batteryPercent != null) {
            Box(modifier = Modifier.align(Alignment.TopEnd).padding(12.dp).clip(RoundedCornerShape(20.dp)).background(Color.White.copy(alpha = 0.12f)).padding(horizontal = 10.dp, vertical = 6.dp)) {
                Text("${batteryPercent}٪", color = Color.White, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold))
            }
        }
        // hint
        if (onHolderClick != null) {
            Box(modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 6.dp).clip(RoundedCornerShape(10.dp)).background(Color.Black.copy(alpha = 0.28f)).padding(horizontal = 8.dp, vertical = 4.dp)) {
                Text(if (isHolderExtracted) "لمس برای بازگشت" else "لمس برای خارج کردن", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp))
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
                if (sweep > 0) drawArc(brush = Brush.sweepGradient(colors = when { (percent ?: 0) > 60 -> listOf(StatusSuccess, Color(0xFF4A8B6A)); (percent ?: 0) > 25 -> listOf(StatusWarning, Color(0xFFC49A4A)); else -> listOf(StatusError, Color(0xFFB85A4A)) }), startAngle = -90f, sweepAngle = sweep, useCenter = false, style = Stroke(width = stroke, cap = StrokeCap.Round))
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
        if (isScanning) Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(color = Indigo400.copy(alpha = alpha * 0.32f), radius = size.minDimension/2 * scale, center = Offset(size.width/2, size.height/2))
            drawCircle(color = Indigo500.copy(alpha = 0.14f), radius = size.minDimension/2 * scale * 1.22f, center = Offset(size.width/2, size.height/2))
        }
        Box(modifier = Modifier.size(72.dp).clip(CircleShape).background(Brush.radialGradient(listOf(Midnight700, Midnight900))), contentAlignment = Alignment.Center) { Text("◉", color = Color.White, fontSize = 26.sp) }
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
