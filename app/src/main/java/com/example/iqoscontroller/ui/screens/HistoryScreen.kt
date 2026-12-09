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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.iqoscontroller.jalali.JalaliDate
import com.example.iqoscontroller.ui.components.*
import com.example.iqoscontroller.ui.theme.*
import com.example.iqoscontroller.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HistoryScreen(viewModel: AppViewModel) {
    val stats by viewModel.usageStats.collectAsState()
    val weekly by viewModel.weeklyTrend.collectAsState()
    var selectedJalali by remember { mutableStateOf<JalaliDate?>(null) }

    val daysWithData = remember(stats, weekly) {
        try { val set = mutableSetOf<String>(); weekly.forEach { if (it.count > 0) set.add(it.dateKey) }; set } catch (_: Exception) { emptySet() }
    }
    var filter by remember { mutableStateOf("TODAY") }

    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("تاریخچه", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, fontSize = 20.sp), color = MaterialTheme.colorScheme.onBackground)
            Text("آمار مصرف بر اساس تقویم جلالی — داده‌های محلی", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        JalaliCalendarView(selectedDate = selectedJalali, onDateSelected = { j -> selectedJalali = j; filter = "SELECTED" }, daysWithData = daysWithData)

        if (selectedJalali != null) {
            val j = selectedJalali!!
            val gregKey = j.toGregorianDateKey()
            val hourly = viewModel.getHourlyBreakdown(gregKey)
            val total = hourly.sumOf { it.count }
            PremiumCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column { Text("${j.weekdayName()} ${j.day} ${j.monthName()}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface); Text(j.toGregorianDateKey(), style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    Box(modifier = Modifier.clip(RoundedCornerShape(20.dp)).background(Indigo50).padding(horizontal = 12.dp, vertical = 7.dp)) { Text("${JalaliDate.toPersianDigits(total.toString())} ترا", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Midnight800) }
                }
                Spacer(Modifier.height(10.dp))
                if (total == 0) Text("هیچ مصرفی برای این روز ثبت نشده است.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                else Column(verticalArrangement = Arrangement.spacedBy(6.dp)) { hourly.filter { it.count > 0 }.forEach { hc -> Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(String.format(Locale.US, "%02d:00 — %02d:00", hc.hour, (hc.hour+1)%24), style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant); Text("${JalaliDate.toPersianDigits(hc.count.toString())} ترا", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface) } } }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            val filters = listOf("TODAY" to "امروز", "WEEK" to "هفته", "MONTH" to "ماه", "YEAR" to "سال")
            filters.forEach { (key, label) ->
                val selected = filter == key
                FilterChip(selected = selected, onClick = { filter = key; selectedJalali = null }, label = { Text(label, style = MaterialTheme.typography.labelSmall) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Midnight800, selectedLabelColor = MaterialTheme.colorScheme.onPrimary), shape = RoundedCornerShape(20.dp))
            }
        }

        val periodValue = when(filter){ "TODAY" -> stats.todayPuffs; "WEEK" -> stats.weekPuffs; "MONTH" -> stats.monthPuffs; "YEAR" -> stats.yearPuffs; "SELECTED" -> selectedJalali?.let { viewModel.getHourlyBreakdown(it.toGregorianDateKey()).sumOf { it.count } } ?: 0; else -> stats.todayPuffs }
        val periodLabel = when(filter){ "TODAY" -> "مصرف امروز"; "WEEK" -> "مصرف این هفته"; "MONTH" -> "مصرف این ماه"; "YEAR" -> "مصرف امسال"; "SELECTED" -> "مصرف روز انتخاب‌شده"; else -> "مصرف" }
        PremiumCard {
            SectionHeader(title = periodLabel, subtitle = "بر اساس داده واقعی دستگاه")
            Spacer(Modifier.height(10.dp))
            Text(text = "${JalaliDate.toPersianDigits(periodValue.toString())} ترا", style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Light, fontSize = 28.sp), color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(6.dp))
            val baselineTxt = when {
                filter == "TODAY" -> { val diff = stats.todayPuffs - stats.yesterdayPuffs; when { diff < 0 -> "امروز ${-diff} ترا کمتر از دیروز"; diff > 0 -> "امروز $diff ترا بیشتر از دیروز"; else -> "مصرف امروز برابر دیروز" } }
                else -> "امروز: ${stats.todayPuffs} | دیروز: ${stats.yesterdayPuffs}"
            }
            Text(baselineTxt, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        PremiumCard {
            SectionHeader(title = "روند هفته", subtitle = "۷ روز گذشته")
            Spacer(Modifier.height(12.dp))
            WeeklyTrendChart(bars = weekly, onBarClick = { bar -> try { val cal = Calendar.getInstance(); val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US); cal.time = fmt.parse(bar.dateKey)!!; selectedJalali = JalaliDate.fromCalendar(cal); filter = "SELECTED" } catch (_: Exception) {} })
            Spacer(Modifier.height(8.dp))
            Text(viewModel.getPeakInsight() ?: "هنوز الگوی مصرفی قابل تحلیل نیست — حداقل ۱۰ ترا ثبت کنید", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        PremiumCard {
            SectionHeader(title = "تراهای امروز", subtitle = "جدیدترین در بالا")
            Spacer(Modifier.height(10.dp))
            val sessions = viewModel.getTodaySessions()
            if (sessions.isEmpty()) Text("هنوز امروز مصرفی ثبت نشده است", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            else Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                sessions.take(12).forEach { s -> Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)).padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text(s.timeStr, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant); Column(horizontalAlignment = Alignment.End) { Text("ترا ${JalaliDate.toPersianDigits(s.sequentialCount.toString())}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface); Text("امروز", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = MaterialTheme.colorScheme.onSurfaceVariant) } } }
            }
        }

        PremiumCard {
            SectionHeader(title = "توزیع زمانی امروز")
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TimeSlotBox(label = "۰۵—۱۲", value = stats.timeSlots.morning, modifier = Modifier.weight(1f))
                TimeSlotBox(label = "۱۲—۱۸", value = stats.timeSlots.afternoon, modifier = Modifier.weight(1f))
                TimeSlotBox(label = "۱۸—۰۰", value = stats.timeSlots.evening, modifier = Modifier.weight(1f))
            }
        }

        PremiumCard {
            SectionHeader(title = "خلاصه ماهانه")
            Spacer(Modifier.height(10.dp))
            val monthlyData = remember(stats) { buildMonthlyData(viewModel) }
            if (monthlyData.isEmpty()) Text("هنوز داده ماهانه کافی نیست", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            else { Column(verticalArrangement = Arrangement.spacedBy(5.dp)) { monthlyData.takeLast(6).forEach { (month, count) -> Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(month, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface); Text("${JalaliDate.toPersianDigits(count.toString())} ترا", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = Midnight700) } } }; Spacer(Modifier.height(12.dp)); MonthlyLineChart(data = monthlyData.takeLast(8)) }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun TimeSlotBox(label: String, value: Int, modifier: Modifier = Modifier) {
    Column(modifier = modifier.clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)).padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(5.dp))
        Text(JalaliDate.toPersianDigits(value.toString()), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 16.sp), color = MaterialTheme.colorScheme.onSurface)
        Text("ترا", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun buildMonthlyData(vm: AppViewModel): List<Pair<String, Int>> {
    return try {
        val f = java.io.File(vm.tracker.let { it.javaClass.getDeclaredField("historyFile").apply { isAccessible = true }.get(it) as java.io.File }.path)
        if (!f.exists()) return emptyList()
        val obj = org.json.JSONObject(f.readText())
        val map = mutableMapOf<String, Int>()
        val keys = obj.keys()
        while (keys.hasNext()) { val k = keys.next(); if (k.endsWith("_puffs")) { val date = k.removeSuffix("_puffs"); if (date.length >= 7) { val month = date.substring(0,7); map[month] = (map[month] ?: 0) + obj.optInt(k, 0) } } }
        map.entries.sortedBy { it.key }.map { it.key to it.value }
    } catch (e: Exception) { emptyList() }
}
