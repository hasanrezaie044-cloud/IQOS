package com.example.iqoscontroller.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.iqoscontroller.UsageTracker
import com.example.iqoscontroller.jalali.JalaliDate
import com.example.iqoscontroller.ui.theme.*

@Composable
fun WeeklyTrendChart(
    bars: List<UsageTracker.DailyBar>,
    onBarClick: (UsageTracker.DailyBar) -> Unit,
    modifier: Modifier = Modifier
) {
    if (bars.isEmpty()) return
    val max = (bars.maxOfOrNull { it.count } ?: 1).coerceAtLeast(1)
    Row(
        modifier = modifier.fillMaxWidth().height(110.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        bars.forEach { bar ->
            val heightFraction = if (max == 0) 0f else bar.count.toFloat() / max
            Column(
                modifier = Modifier.weight(1f).clickable { onBarClick(bar) }.padding(horizontal = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(
                    text = if (bar.count > 0) JalaliDate.toPersianDigits(bar.count.toString()) else "",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.height(14.dp)
                )
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((14 + 68 * heightFraction).dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (bar.isToday) Brush.verticalGradient(listOf(Midnight700, Midnight500))
                            else Brush.verticalGradient(listOf(Color(0xFFE8E0D0), Color(0xFFD8CDC0)))
                        )
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    text = bar.labelFa,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = if (bar.isToday) FontWeight.Bold else FontWeight.Normal),
                    color = if (bar.isToday) Midnight800 else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun MonthlyLineChart(
    data: List<Pair<String, Int>>,
    modifier: Modifier = Modifier
) {
    if (data.size < 2) return
    val max = (data.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
    Canvas(modifier = modifier.fillMaxWidth().height(90.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)).padding(12.dp)) {
        val w = size.width
        val h = size.height
        if (data.isEmpty()) return@Canvas
        val stepX = w / (data.size - 1).coerceAtLeast(1)
        val path = Path()
        val points = data.mapIndexed { i, (_, v) ->
            Offset(i * stepX, h - (v.toFloat() / max) * h * 0.85f - h*0.07f)
        }
        path.moveTo(points[0].x, points[0].y)
        for (i in 1 until points.size) {
            val p0 = points[i-1]
            val p1 = points[i]
            val midX = (p0.x + p1.x)/2
            path.cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
        }
        drawPath(path, brush = Brush.linearGradient(listOf(Midnight700, Indigo500)), style = Stroke(width = 2.5.dp.toPx()))
        points.forEach { pt ->
            drawCircle(color = Color.White, radius = 5.dp.toPx(), center = pt)
            drawCircle(brush = Brush.radialGradient(listOf(Midnight700, Midnight500)), radius = 3.5.dp.toPx(), center = pt)
        }
    }
}
