package com.example.iqoscontroller.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.iqoscontroller.ui.theme.*

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    val card: @Composable () -> Unit = {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF1A2342).copy(alpha = 0.92f), Color(0xFF111832).copy(alpha = 0.92f))
                    ),
                    shape = shape
                )
                .padding(14.dp)
        ) { content() }
    }
    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) { Box(modifier = Modifier.background(Brush.linearGradient(listOf(Color(0xFF1A2342).copy(alpha = 0.92f), Color(0xFF111832).copy(alpha = 0.92f))), shape = shape)) { Column(modifier = Modifier.padding(14.dp)) { content() } } }
    } else {
        Card(
            modifier = modifier,
            shape = shape,
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) { Box(modifier = Modifier.background(Brush.linearGradient(listOf(Color(0xFF1A2342).copy(alpha = 0.92f), Color(0xFF111832).copy(alpha = 0.92f))), shape = shape)) { Column(modifier = Modifier.padding(14.dp)) { content() } } }
    }
}

@Composable
fun GlassBentoCard(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    icon: @Composable () -> Unit,
    onClick: (() -> Unit)? = null
) {
    GlassCard(modifier = modifier, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.08f)), contentAlignment = Alignment.Center) { icon() }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp), color = Color.White)
                Text(subtitle, style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = Color.White.copy(alpha = 0.65f))
            }
            Box(modifier = Modifier.size(28.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.08f)), contentAlignment = Alignment.Center) {
                Text("›", color = Color.White.copy(alpha = 0.7f), fontSize = 16.sp)
            }
        }
    }
}

@Composable
fun NeonBatteryRing(percent: Int?, modifier: Modifier = Modifier) {
    val p = (percent ?: 0).coerceIn(0, 100)
    val sweep = p / 100f * 360f
    androidx.compose.foundation.Canvas(modifier = modifier.size(96.dp)) {
        val stroke = 10.dp.toPx()
        drawCircle(color = Color.White.copy(alpha = 0.08f), style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke))
        if (p > 0) {
            drawArc(
                brush = Brush.sweepGradient(colors = listOf(NeonCyan, NeonViolet, NeonCyan)),
                startAngle = -90f,
                sweepAngle = sweep,
                useCenter = false,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            )
            // inner glow
            drawCircle(
                brush = Brush.radialGradient(colors = listOf(NeonCyan.copy(alpha = 0.18f), Color.Transparent)),
                radius = size.minDimension * 0.42f
            )
        }
    }
}

@Composable
fun StatusPillGlass(text: String, color: Color = NeonCyan) {
    Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.08f), border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f))) {
        Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
            Text(text, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp), color = Color.White)
        }
    }
}
