package com.example.iqoscontroller.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.iqoscontroller.ui.theme.*

// 6.3 — Refined minimal: 18-20dp radius, soft 6dp shadow, improved hierarchy
@Composable
fun MinimalCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = modifier.shadow(6.dp, shape, clip = false, ambientColor = LightCardShadow, spotColor = LightCardShadow),
            shape = shape,
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, LightOutline.copy(alpha = 0.92f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp, pressedElevation = 0.dp)
        ) { Column(modifier = Modifier.padding(16.dp)) { content() } }
    } else {
        Card(
            modifier = modifier.shadow(6.dp, shape, clip = false, ambientColor = LightCardShadow, spotColor = LightCardShadow),
            shape = shape,
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, LightOutline.copy(alpha = 0.92f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) { Column(modifier = Modifier.padding(16.dp)) { content() } }
    }
}

@Composable
fun MinimalKpiCard(label: String, value: String, change: String, dotColor: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.shadow(4.dp, RoundedCornerShape(16.dp), clip = false, ambientColor = LightCardShadow, spotColor = LightCardShadow),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, LightOutlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(dotColor))
                Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium), color = LightOnSurfaceVariant)
            }
            Spacer(Modifier.height(10.dp))
            Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 20.sp, letterSpacing = 0.2.sp), color = LightOnSurface)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("▲", color = StatusSuccess, fontSize = 9.sp)
                Text(change, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold), color = StatusSuccess)
                Text("نسبت به ماه قبل", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = LightOnSurfaceVariant)
            }
        }
    }
}

@Composable
fun MinimalHeroBatteryRing(percent: Int, modifier: Modifier = Modifier) {
    Box(contentAlignment = Alignment.Center, modifier = modifier.size(88.dp)) {
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 4.5.dp.toPx()
            drawCircle(color = Color.White.copy(alpha = 0.13f), style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke))
            val sweep = percent / 100f * 360f
            if (sweep > 0) drawArc(
                color = Color(0xFFCFE2D8),
                startAngle = -90f, sweepAngle = sweep, useCenter = false,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("${percent}%", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 16.sp), color = Color.White)
            Text("شارژ", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = Color.White.copy(alpha = 0.68f))
        }
    }
}
