package com.example.iqoscontroller.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.iqoscontroller.DeviceState
import com.example.iqoscontroller.jalali.JalaliDate
import com.example.iqoscontroller.ui.components.*
import com.example.iqoscontroller.ui.theme.*
import com.example.iqoscontroller.viewmodel.AppViewModel

@Composable
fun HomeScreen(viewModel: AppViewModel, onNavigateToSensors: () -> Unit, onNavigateToHistory: () -> Unit, onConnectClick: () -> Unit, onDisconnectClick: () -> Unit) {
    val snapshot by viewModel.snapshot.collectAsState()
    val state by viewModel.connectionState.collectAsState()
    val isConnected by viewModel.isConnected.collectAsState()
    val stats by viewModel.usageStats.collectAsState()
    val weekly by viewModel.weeklyTrend.collectAsState()
    val animationsEnabled by viewModel.settings.animationsEnabledFlow.collectAsState()
    var holderExtracted by remember { mutableStateOf(false) }
    val todayJalali = remember { JalaliDate.today() }

    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text(JalaliDate.toPersianDigits("${todayJalali.day} ${todayJalali.monthName()} ${todayJalali.year}"), style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("ایکاس شما آماده است", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, fontSize = 18.sp), color = MaterialTheme.colorScheme.onSurface)
                Text("سلام، خوش آمدید", style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            StatusPill(
                text = when (state) { DeviceState.READY -> "آماده"; DeviceState.CONNECTED -> "متصل"; DeviceState.CONNECTING, DeviceState.SCANNING, DeviceState.DISCOVERING_SERVICES -> "در حال اتصال"; DeviceState.BUSY -> "مشغول"; DeviceState.ERROR -> "خطا"; DeviceState.DISCONNECTED -> "قطع"; else -> "قطع" },
                color = when (state) { DeviceState.READY, DeviceState.CONNECTED -> StatusSuccess; DeviceState.ERROR -> StatusError; else -> Graphite400 }
            )
        }

        // Hero 6.0
        if (animationsEnabled) {
            AnimatedVisibility(visible = true, enter = fadeIn(tween(420)) + slideInVertically(tween(420)) { it / 12 }) {
                DeviceHeroIllustration(
                    batteryPercent = snapshot.displayPercent(), isConnected = isConnected,
                    isHolderExtracted = holderExtracted, onHolderClick = { holderExtracted = !holderExtracted },
                    animationsEnabled = true
                )
            }
        } else {
            DeviceHeroIllustration(batteryPercent = snapshot.displayPercent(), isConnected = isConnected, isHolderExtracted = holderExtracted, onHolderClick = { holderExtracted = !holderExtracted }, animationsEnabled = false)
        }

        // Holder hint card
        if (isConnected) {
            PremiumCard(elevated = false) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(Midnight800.copy(alpha = 0.08f)), contentAlignment = Alignment.Center) { Text(if (holderExtracted) "↓" else "↑", color = Midnight800, fontSize = 14.sp) }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(if (holderExtracted) "هولدر خارج شده — آماده مصرف" else "هولدر داخل پاکت — برای مصرف خارج کنید", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, fontSize = 12.sp), color = MaterialTheme.colorScheme.onSurface)
                        Text("انیمیشن واقعی استخراج — لمس روی هولدر", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Connect CTA
        if (!isConnected) {
            Button(onClick = onConnectClick, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = Midnight800, contentColor = Color.White)) {
                Icon(Icons.Default.Bluetooth, contentDescription = null, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text("جستجو و اتصال به دستگاه", style = MaterialTheme.typography.titleSmall)
            }
            Text("برای مشاهده وضعیت زنده، دستگاه را نزدیک نگه دارید", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        } else {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onDisconnectClick, modifier = Modifier.weight(1f).height(48.dp), shape = RoundedCornerShape(14.dp)) { Text("قطع اتصال") }
                Button(onClick = { viewModel.refreshFullSnapshot() }, modifier = Modifier.weight(1f).height(48.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = Midnight800)) { Text("بروزرسانی") }
            }
        }

        // Identity
        PremiumCard(elevated = false) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(modifier = Modifier.size(44.dp).clip(CircleShape).background(Midnight800.copy(alpha = 0.08f)), contentAlignment = Alignment.Center) { Text("IQ", color = Midnight800, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)) }
                Column(modifier = Modifier.weight(1f)) {
                    Text(snapshot.model.displayName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                    Text(snapshot.address?.let { "آدرس: $it" } ?: "مدل: ${snapshot.model.displayName}", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                SignalIndicator(rssi = snapshot.rssi)
            }
            if (snapshot.firmwareRevision != null || snapshot.serialNumber != null) {
                Spacer(Modifier.height(10.dp)); DividerPremium(); Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column { Text("سریال", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = MaterialTheme.colorScheme.onSurfaceVariant); Text(snapshot.serialNumber ?: "—", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface) }
                    Column(horizontalAlignment = Alignment.End) { Text("فریمور", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = MaterialTheme.colorScheme.onSurfaceVariant); Text(snapshot.firmwareRevision ?: snapshot.softwareRevision ?: "—", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface) }
                }
            }
        }

        // Metrics
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard(label = "امروز", value = JalaliDate.toPersianDigits(stats.todayPuffs.toString()), subValue = "ترا", modifier = Modifier.weight(1f))
            MetricCard(label = "این هفته", value = JalaliDate.toPersianDigits(stats.weekPuffs.toString()), subValue = "ترا", modifier = Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard(label = "کل عمر", value = snapshot.lifetimePuffCount?.let { JalaliDate.toPersianDigits(it.toString()) } ?: "—", subValue = "از حافظه", modifier = Modifier.weight(1f))
            MetricCard(label = "روزهای سرویس", value = snapshot.daysUsed?.let { JalaliDate.toPersianDigits(it.toString()) + " روز" } ?: "—", subValue = "کارکرد", modifier = Modifier.weight(1f))
        }

        // Weekly
        PremiumCard {
            SectionHeader(title = "مصرف هفتگی", subtitle = "۷ روز گذشته — لمس برای جزئیات")
            Spacer(Modifier.height(12.dp))
            WeeklyTrendChart(bars = weekly, onBarClick = { onNavigateToHistory() })
            Spacer(Modifier.height(8.dp))
            Text("میانگین روزانه: ${if (weekly.isNotEmpty()) JalaliDate.toPersianDigits((weekly.sumOf { it.count } / 7).toString()) else "—"} ترا", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        PremiumCard {
            SectionHeader(title = "روند ماهانه", subtitle = "۶ ماه اخیر")
            Spacer(Modifier.height(12.dp))
            val monthly = remember(stats) { buildMonthlyForHome(viewModel) }
            if (monthly.isEmpty()) Text("هنوز داده کافی نیست", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            else {
                MonthlyLineChart(data = monthly.takeLast(6))
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    monthly.takeLast(6).forEach { (m, c) -> Column(horizontalAlignment = Alignment.CenterHorizontally) { Text(m.takeLast(2), style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = MaterialTheme.colorScheme.onSurfaceVariant); Text(JalaliDate.toPersianDigits(c.toString()), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp), color = Midnight800) } }
                }
            }
        }

        // Shortcuts
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ElevatedCard(onClick = onNavigateToSensors, modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp), colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(Midnight800.copy(alpha = 0.08f)), contentAlignment = Alignment.Center) { Icon(Icons.Default.Settings, contentDescription = null, tint = Midnight800, modifier = Modifier.size(18.dp)) }
                    Spacer(Modifier.height(6.dp)); Text("حالت استاندارد", style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurface); Text("تجربه متعادل", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            ElevatedCard(onClick = onNavigateToSensors, modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp), colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(StatusSuccess.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) { Icon(Icons.Default.GraphicEq, contentDescription = null, tint = StatusSuccess, modifier = Modifier.size(18.dp)) }
                    Spacer(Modifier.height(6.dp)); Text("حالت Performance", style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurface); Text("طعم قوی‌تر", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        PremiumCard(onClick = onNavigateToSensors) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(Midnight800), contentAlignment = Alignment.Center) { Icon(Icons.Default.Tune, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp)) }
                Column(modifier = Modifier.weight(1f)) { Text("تنظیمات دستگاه", style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp), color = MaterialTheme.colorScheme.onSurface); Text("شخصی‌سازی تجربه", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant) }
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        if (snapshot.lastUpdatedAt != null) Text("آخرین همگام‌سازی: ${formatLastSync(snapshot.lastUpdatedAt!!)}", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
    }
}

private fun formatLastSync(millis: Long): String {
    val cal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("Asia/Tehran")).apply { timeInMillis = millis }
    val jd = JalaliDate.fromCalendar(cal)
    val time = String.format(java.util.Locale.US, "%02d:%02d", cal.get(java.util.Calendar.HOUR_OF_DAY), cal.get(java.util.Calendar.MINUTE))
    return "${jd.day} ${jd.monthName()}، ساعت $time"
}

private fun buildMonthlyForHome(vm: AppViewModel): List<Pair<String, Int>> {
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
