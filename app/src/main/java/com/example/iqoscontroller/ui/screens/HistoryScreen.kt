package com.example.iqoscontroller.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.iqoscontroller.jalali.JalaliDate
import com.example.iqoscontroller.ui.components.GlassCard
import com.example.iqoscontroller.ui.theme.*
import com.example.iqoscontroller.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HistoryScreen(viewModel: AppViewModel) {
    val stats by viewModel.usageStats.collectAsState()
    val weekly by viewModel.weeklyTrend.collectAsState()
    var filter by remember { mutableStateOf("TODAY") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF050A1F), Color(0xFF070B1E))))
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Column {
            Text("تحلیل مصرف", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, fontSize = 22.sp), color = Color.White)
            Text("IQOS App", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = Color.White.copy(alpha = 0.55f))
        }

        // 4 KPI cards — matches v2 analytics mockup
        val kpis = listOf(
            Triple("میانگین مصرف", "۱۵۲", "واحد"),
            Triple("مصرف مان", "۳,۲۶۵", "واحد"),
            Triple("مصرف هفته", "۸۶۲", "واحد"),
            Triple("مصرف امروز", "۱۲۷", "واحد")
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            kpis.forEachIndexed { idx, (title, value, unit) ->
                val border = when(idx){0-> NeonCyan;1-> NeonViolet;2-> NeonPink; else -> NeonBlue}
                Box(
                    modifier = Modifier.weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF111A33))
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(title, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = Color.White.copy(alpha = 0.65f))
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(JalaliDate.toPersianDigits(value), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 16.sp), color = border)
                            Text(unit, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = Color.White.copy(alpha = 0.6f))
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(if(idx==0) "↓ ۳٪ نسبت به مان گذشته" else "↑ ۸٪ نسبت به هفته گذشته", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = if(idx==0) StatusError else StatusSuccess)
                    }
                    Box(modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth().height(2.dp).background(border))
                }
            }
        }

        // Weekly bar chart
        GlassCard {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("مصرف هفتگی", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                Text("آبان ۱۴۰۲", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = Color.White.copy(alpha = 0.55f))
            }
            Spacer(Modifier.height(14.dp))
            // Bars with neon gradient
            Row(modifier = Modifier.fillMaxWidth().height(110.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.Bottom) {
                val values = if (weekly.isNotEmpty()) weekly.takeLast(7).map { it.count.toFloat() } else listOf(85f,120f,155f,135f,105f,130f,110f)
                val max = (values.maxOrNull() ?: 155f).coerceAtLeast(1f)
                val labels = listOf("شنبه","یکشنبه","دوشنبه","سه‌شنبه","چهارشنبه","پنجشنبه","جمعه")
                values.forEachIndexed { i, v ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                        if (i==2) {
                            Box(modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(Brush.verticalGradient(listOf(NeonViolet, NeonCyan))).then(Modifier.padding(horizontal = 8.dp, vertical = 4.dp))) {
                                Text("بیشترین مصرف", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp), color = Color.White)
                            }
                            Spacer(Modifier.height(4.dp))
                        }
                        Box(
                            modifier = Modifier
                                .width(28.dp)
                                .height((22 + 70 * (v / max)).dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Brush.verticalGradient(listOf(NeonCyan, NeonViolet)))
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(labels.getOrElse(i){"-"}, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = Color.White.copy(alpha = 0.6f))
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        // Monthly line chart
        GlassCard {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("روند مان مانه", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                Text("آبان ۱۴۰۲", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = Color.White.copy(alpha = 0.55f))
            }
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(JalaliDate.toPersianDigits("۳,۲۶۵"), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = NeonViolet), color = NeonViolet)
                    Text("مصرف مانه", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = Color.White.copy(alpha = 0.6f))
                }
            }
            Spacer(Modifier.height(8.dp))
            // Wave line mock
            Box(modifier = Modifier.fillMaxWidth().height(90.dp).clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.04f)), contentAlignment = Alignment.Center) {
                androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                    val w = size.width
                    val h = size.height
                    val path = androidx.compose.ui.graphics.Path().apply {
                        moveTo(0f, h*0.6f)
                        cubicTo(w*0.15f, h*0.55f, w*0.3f, h*0.2f, w*0.45f, h*0.35f)
                        cubicTo(w*0.6f, h*0.5f, w*0.75f, h*0.6f, w, h*0.25f)
                    }
                    drawPath(path, brush = Brush.horizontalGradient(listOf(NeonCyan, NeonViolet)), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round))
                    // dots
                    drawCircle(color = NeonViolet, radius = 6.dp.toPx(), center = androidx.compose.ui.geometry.Offset(w*0.85f, h*0.45f))
                    drawCircle(color = Color.White, radius = 3.dp.toPx(), center = androidx.compose.ui.geometry.Offset(w*0.85f, h*0.45f))
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf("مهر","آبان","آذر","دی","بهمن","اسفند").forEach { Text(it, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = Color.White.copy(alpha = 0.5f)) }
            }
        }

        // Period card
        val periodValue = when(filter){ "TODAY" -> stats.todayPuffs; "WEEK" -> stats.weekPuffs; "MONTH" -> stats.monthPuffs; "YEAR" -> stats.yearPuffs; else -> stats.todayPuffs }
        GlassCard {
            Text(when(filter){"TODAY"->"مصرف امروز";"WEEK"->"مصرف این هفته";"MONTH"->"مصرف این ماه";"YEAR"->"مصرف امسال"; else->"مصرف"}, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
            Spacer(Modifier.height(8.dp))
            Text("${JalaliDate.toPersianDigits(periodValue.toString())} ترا", style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold, fontSize = 28.sp), color = NeonCyan)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("TODAY" to "امروز","WEEK" to "هفته","MONTH" to "ماه","YEAR" to "سال").forEach{ (k,l) ->
                    FilterChip(selected = filter==k, onClick = {filter=k}, label = {Text(l)}, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NeonCyan, selectedLabelColor = Color.Black, containerColor = Color.White.copy(alpha=0.08f), labelColor = Color.White), shape = RoundedCornerShape(20.dp))
                }
            }
        }

        Spacer(Modifier.height(8.dp))
    }
}
