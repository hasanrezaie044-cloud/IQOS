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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.iqoscontroller.jalali.JalaliDate
import com.example.iqoscontroller.ui.components.MinimalCard
import com.example.iqoscontroller.ui.components.MinimalKpiCard
import com.example.iqoscontroller.ui.theme.*
import com.example.iqoscontroller.viewmodel.AppViewModel

@Composable
fun HistoryScreen(viewModel: AppViewModel) {
    val stats by viewModel.usageStats.collectAsState()
    val weekly by viewModel.weeklyTrend.collectAsState()
    var filter by remember { mutableStateOf("TODAY") }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(modifier=Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween, verticalAlignment=Alignment.CenterVertically){
            Column{
                Text("تحلیل‌ها", style=MaterialTheme.typography.headlineSmall.copy(fontWeight=FontWeight.Bold, fontSize=22.sp), color=MaterialTheme.colorScheme.onBackground)
                Text("نگاهی روشن به مسیر رشد شما", style=MaterialTheme.typography.labelSmall.copy(fontSize=11.sp), color=MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Surface(shape=RoundedCornerShape(20.dp), color=Color.White, border=androidx.compose.foundation.BorderStroke(1.dp, LightOutline), tonalElevation=0.dp){
                Row(modifier=Modifier.padding(horizontal=12.dp, vertical=8.dp), verticalAlignment=Alignment.CenterVertically, horizontalArrangement=Arrangement.spacedBy(6.dp)){
                    Icon(androidx.compose.material.icons.Icons.Default.CalendarToday, null, tint=MaterialTheme.colorScheme.onSurfaceVariant, modifier=Modifier.size(16.dp))
                    Text("۲۰۲۶", style=MaterialTheme.typography.labelMedium, color=MaterialTheme.colorScheme.onSurface)
                    Text("▾", style=MaterialTheme.typography.labelSmall, color=MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // 4 KPI cards 2x2 minimal
        Row(modifier=Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.spacedBy(10.dp)){
            MinimalKpiCard(label="نصب‌های جدید", value=JalaliDate.toPersianDigits("۳,۹۲۰"), change="+۸٪", dotColor=Color(0xFF6B8CA6), modifier=Modifier.weight(1f))
            MinimalKpiCard(label="کاربران فعال", value=JalaliDate.toPersianDigits("۱۲,۴۸۰"), change="+۱۲٪", dotColor=AccentSage, modifier=Modifier.weight(1f))
        }
        Row(modifier=Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.spacedBy(10.dp)){
            MinimalKpiCard(label="نرخ نگهداشت", value="۷۱٪", change="+۴٪", dotColor=Color(0xFFB9A7C8), modifier=Modifier.weight(1f))
            MinimalKpiCard(label="میانگین زمان استفاده", value=JalaliDate.toPersianDigits("۴.۲ دقیقه"), change="+۶٪", dotColor=AccentCopper, modifier=Modifier.weight(1f))
        }

        // Bar chart نصب‌های ماهانه
        MinimalCard {
            Row(modifier=Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween, verticalAlignment=Alignment.CenterVertically){
                Column{
                    Text("نصب‌های ماهانه", style=MaterialTheme.typography.titleSmall.copy(fontWeight=FontWeight.Bold), color=MaterialTheme.colorScheme.onSurface)
                    Text("روند ۷ ماه گذشته", style=MaterialTheme.typography.labelSmall.copy(fontSize=11.sp), color=MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text("مشاهده همه ›", style=MaterialTheme.typography.labelSmall.copy(fontSize=11.sp), color=MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(14.dp))
            // Minimal bars
            Row(modifier=Modifier.fillMaxWidth().height(90.dp), horizontalArrangement=Arrangement.SpaceEvenly, verticalAlignment=Alignment.Bottom){
                val vals = listOf(0.55f, 0.68f, 0.82f, 0.72f, 1f, 0.67f, 0.88f)
                val labels = listOf("تیر","مرداد","شهریور","مهر","آبان","آذر","دی")
                vals.forEachIndexed{ i, v ->
                    Column(horizontalAlignment=Alignment.CenterHorizontally){
                        if(i==4) {
                            Surface(shape=RoundedCornerShape(8.dp), color=Color.White, shadowElevation=2.dp, border=androidx.compose.foundation.BorderStroke(1.dp, LightOutline)){
                                Text(JalaliDate.toPersianDigits("۳,۹۲۰"), style=MaterialTheme.typography.labelSmall.copy(fontWeight=FontWeight.Bold, fontSize=10.sp), color=MaterialTheme.colorScheme.onSurface, modifier=Modifier.padding(horizontal=6.dp, vertical=2.dp))
                            }
                            Spacer(Modifier.height(4.dp))
                        } else Spacer(Modifier.height(18.dp))
                        Box(modifier=Modifier.width(32.dp).height((24+48*v).dp).clip(RoundedCornerShape(6.dp)).background(if(i==4) Midnight800 else Color(0xFFE9E2D6)))
                        Spacer(Modifier.height(6.dp))
                        Text(labels[i], style=MaterialTheme.typography.labelSmall.copy(fontSize=10.sp), color=MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Line chart کاربران فعال ماهانه
        MinimalCard {
            Row(modifier=Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween){
                Column{
                    Text("کاربران فعال ماهانه", style=MaterialTheme.typography.titleSmall.copy(fontWeight=FontWeight.Bold), color=MaterialTheme.colorScheme.onSurface)
                    Text("روند رشد در سال ۲۰۲۶", style=MaterialTheme.typography.labelSmall.copy(fontSize=11.sp), color=MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text("مشاهده همه ›", style=MaterialTheme.typography.labelSmall.copy(fontSize=11.sp), color=MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(12.dp))
            // Minimal line chart mock with Canvas
            Box(modifier=Modifier.fillMaxWidth().height(110.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFFF2EEE7).copy(alpha=0.5f)), contentAlignment=Alignment.Center){
                androidx.compose.foundation.Canvas(modifier=Modifier.fillMaxSize().padding(12.dp)){
                    val w=size.width; val h=size.height
                    val pts = listOf(0.15f,0.35f,0.55f,0.42f,0.32f,0.58f,0.68f,0.62f,0.78f,0.72f,0.92f,1f)
                    val path = androidx.compose.ui.graphics.Path().apply{
                        moveTo(0f, h*(1-pts[0]*0.7f))
                        pts.forEachIndexed{ i, v -> if(i>0) lineTo(w*i/(pts.size-1), h*(1-v*0.7f)) }
                    }
                    drawPath(path, color=Color(0xFF0F1B33), style=androidx.compose.ui.graphics.drawscope.Stroke(width=2.dp.toPx(), cap=androidx.compose.ui.graphics.StrokeCap.Round))
                    // dots
                    pts.forEachIndexed{ i,v -> drawCircle(color=Color.White, radius=5.dp.toPx(), center=androidx.compose.ui.geometry.Offset(w*i/(pts.size-1), h*(1-v*0.7f))); drawCircle(color=Color(0xFF0F1B33), radius=3.dp.toPx(), center=androidx.compose.ui.geometry.Offset(w*i/(pts.size-1), h*(1-v*0.7f))) }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier=Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween){
                listOf("فروردین","اردیبهشت","خرداد","تیر","مرداد","شهریور","مهر","آبان","آذر","دی","بهمن","اسفند").take(12).forEach{ Text(it, style=MaterialTheme.typography.labelSmall.copy(fontSize=8.sp), color=MaterialTheme.colorScheme.onSurfaceVariant) }
            }
        }

        // Period filter + value (preserve app data)
        MinimalCard {
            val periodValue = when(filter){ "TODAY"->stats.todayPuffs;"WEEK"->stats.weekPuffs;"MONTH"->stats.monthPuffs;"YEAR"->stats.yearPuffs; else->stats.todayPuffs}
            Text("مصرف امروز", style=MaterialTheme.typography.titleSmall.copy(fontWeight=FontWeight.Bold), color=MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(8.dp))
            Text("${JalaliDate.toPersianDigits(periodValue.toString())} ترا", style=MaterialTheme.typography.headlineMedium.copy(fontWeight=FontWeight.Bold, color=Midnight800), color=Midnight800)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){
                listOf("TODAY" to "امروز","WEEK" to "هفته","MONTH" to "ماه","YEAR" to "سال").forEach{ (k,l) ->
                    val sel=filter==k
                    FilterChip(selected=sel, onClick={filter=k}, label={Text(l, style=MaterialTheme.typography.labelSmall)}, shape=RoundedCornerShape(20.dp), colors=FilterChipDefaults.filterChipColors(selectedContainerColor=Midnight800, selectedLabelColor=Color.White, containerColor=Color.White, labelColor=MaterialTheme.colorScheme.onSurfaceVariant))
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}
