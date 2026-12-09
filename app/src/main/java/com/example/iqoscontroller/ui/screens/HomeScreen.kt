package com.example.iqoscontroller.ui.screens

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
import androidx.compose.ui.graphics.Brush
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
    val todayJalali = remember { JalaliDate.today() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(colors = listOf(Color(0xFF050A1F), Color(0xFF0A1433), Color(0xFF050A1F)))
            )
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top bar — IQOS pill + profile
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("9:41", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium), color = Color.White.copy(alpha = 0.9f))
            }
            Surface(shape = RoundedCornerShape(20.dp), color = Color(0xFF111A33).copy(alpha = 0.9f), border = androidx.compose.foundation.BorderStroke(1.dp, NeonCyan.copy(alpha = 0.35f))) {
                Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(NeonCyan))
                    Text("IQOS", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp), color = Color.White)
                    Text("${snapshot.displayPercent() ?: 75}%", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = NeonCyan)
                    Icon(Icons.Default.BatteryFull, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.SignalCellularAlt, contentDescription = null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                Icon(Icons.Default.Wifi, contentDescription = null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                Box(modifier = Modifier.size(28.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.08f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
        }

        // Hero dark with device + 75% ring — matches v2 mockup
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.linearGradient(colors = listOf(Color(0xFF0B1430), Color(0xFF0A0E28))))
                .padding(16.dp)
        ) {
            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("IQOS", style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 4.sp, fontWeight = FontWeight.Bold), color = Color.White.copy(alpha = 0.9f))
                        Text("ILUMA", style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 6.sp, fontWeight = FontWeight.Light), color = Color.White.copy(alpha = 0.7f))
                        Spacer(Modifier.height(12.dp))
                        Text("ایکاس شما\nآماده است", style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 34.sp), color = Color.White, textAlign = TextAlign.Start)
                        Spacer(Modifier.height(8.dp))
                        Text("تجربه‌ای هوشمندتر،\nپاک‌تر و لذت‌بخش‌تر", style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, lineHeight = 16.sp), color = Color.White.copy(alpha = 0.6f))
                    }
                    // Device mock — CSS-like device with glow
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(140.dp, 160.dp)) {
                        Box(
                            modifier = Modifier
                                .size(54.dp, 140.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(Brush.verticalGradient(listOf(Color(0xFF2A3A5A), Color(0xFF0F1B33))))
                                .padding(6.dp)
                        ) {
                            Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceBetween) {
                                Box(modifier = Modifier.size(28.dp, 6.dp).clip(RoundedCornerShape(4.dp)).background(NeonCyan.copy(alpha = 0.9f)))
                                Box(modifier = Modifier.size(18.dp, 32.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFF111832).copy(alpha = 0.8f)))
                                Text("IQOS", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp), color = Color.White.copy(alpha = 0.5f))
                            }
                        }
                        // pocket shadow
                        Box(modifier = Modifier.align(Alignment.BottomStart).offset(x = (-8).dp, y = 12.dp).size(90.dp, 110.dp).clip(RoundedCornerShape(18.dp)).background(Color(0xFF0D1530).copy(alpha = 0.95f)))
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    GlassCard(modifier = Modifier.weight(1f)) {
                        Column {
                            Text("IQOS ILUMA", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, letterSpacing = 0.8.sp), color = Color.White.copy(alpha = 0.6f))
                            Text("Prime", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                            Spacer(Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(StatusSuccess))
                                Text("متصل", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = Color.White.copy(alpha = 0.8f))
                            }
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    // 75% ring
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(contentAlignment = Alignment.Center) {
                            NeonBatteryRing(percent = snapshot.displayPercent() ?: 75, modifier = Modifier.size(96.dp))
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${snapshot.displayPercent() ?: 75}%", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold, fontSize = 26.sp), color = Color.White)
                                Icon(Icons.Default.BatteryChargingFull, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(14.dp))
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Default.Bolt, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(12.dp))
                            Text("شارژ باتری", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = Color.White.copy(alpha = 0.7f))
                        }
                    }
                }
                if (!isConnected) {
                    Spacer(Modifier.height(14.dp))
                    Button(onClick = onConnectClick, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Color.Black)) {
                        Icon(Icons.Default.Bluetooth, contentDescription = null, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text("جستجو و اتصال", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    }
                } else {
                    Spacer(Modifier.height(14.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = onDisconnectClick, modifier = Modifier.weight(1f).height(44.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White), border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))) { Text("قطع اتصال", style = MaterialTheme.typography.labelMedium) }
                        Button(onClick = { viewModel.refreshFullSnapshot() }, modifier = Modifier.weight(1f).height(44.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Midnight900)) { Text("بروزرسانی", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)) }
                    }
                }
            }
        }

        // Bento 2x2
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassCard(modifier = Modifier.weight(1f)) {
                Column {
                    Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.08f)), contentAlignment = Alignment.Center) { Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp)) }
                    Spacer(Modifier.height(10.dp))
                    Text("حالت‌های استفاده", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp), color = Color.White)
                    Text("استاندارد / پوست / سنسور", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = Color.White.copy(alpha = 0.55f))
                    Spacer(Modifier.height(10.dp))
                    Box(modifier = Modifier.size(28.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.08f)), contentAlignment = Alignment.Center) { Text("›", color = Color.White, fontSize = 16.sp) }
                }
            }
            GlassCard(modifier = Modifier.weight(1f)) {
                Column {
                    Box(modifier = Modifier.size(72.dp).clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.06f)), contentAlignment = Alignment.Center) {
                        Text("TEREA", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp), color = Color.White.copy(alpha = 0.9f))
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("استیک‌ها", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp), color = Color.White)
                    Text("موجودی: ۱۸ عدد", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = Color.White.copy(alpha = 0.55f))
                    Spacer(Modifier.height(10.dp))
                    Box(modifier = Modifier.size(28.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.08f)), contentAlignment = Alignment.Center) { Text("›", color = Color.White, fontSize = 16.sp) }
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassCard(modifier = Modifier.weight(1f), onClick = onNavigateToHistory) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Column {
                        Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.08f)), contentAlignment = Alignment.Center) { Icon(Icons.Default.BarChart, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp)) }
                        Spacer(Modifier.height(10.dp))
                        Text("آمار مصرف", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp), color = Color.White)
                        Text("امروز ۶ بار", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = Color.White.copy(alpha = 0.55f))
                    }
                    CanvasStackBars()
                }
            }
            GlassCard(modifier = Modifier.weight(1f), onClick = onNavigateToSensors) {
                Column {
                    Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.08f)), contentAlignment = Alignment.Center) { Icon(Icons.Default.Settings, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp)) }
                    Spacer(Modifier.height(10.dp))
                    Text("تنظیمات", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp), color = Color.White)
                    Text("دستگاه و برنامه", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = Color.White.copy(alpha = 0.55f))
                    Spacer(Modifier.height(10.dp))
                    Box(modifier = Modifier.size(28.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.08f)), contentAlignment = Alignment.Center) { Text("›", color = Color.White, fontSize = 16.sp) }
                }
            }
        }

        // Banner LESS SMOKE
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Brush.horizontalGradient(listOf(Color(0xFF0A1A3A), Color(0xFF1A2A5A)))
                )
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text("LESS SMOKE", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp), color = Color.White)
                    Text("MORE LIFE", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp), color = Color.White)
                    Text("IQOS ILUMA", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, letterSpacing = 1.sp), color = Color.White.copy(alpha = 0.6f))
                }
                Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) { Text("›", color = Color.White, fontSize = 18.sp) }
            }
        }

        // Identity compact
        GlassCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(NeonCyan.copy(alpha = 0.18f)), contentAlignment = Alignment.Center) { Text("IQ", color = NeonCyan, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)) }
                Column(modifier = Modifier.weight(1f)) {
                    Text(snapshot.model.displayName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                    Text(snapshot.address?.let { "آدرس: $it" } ?: "آماده اتصال", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = Color.White.copy(alpha = 0.6f))
                }
                StatusPillGlass(text = when (state) { DeviceState.READY -> "آماده"; DeviceState.CONNECTED -> "متصل"; else -> "قطع" }, color = if (isConnected) StatusSuccess else Graphite400)
            }
        }

        if (snapshot.lastUpdatedAt != null) Text("آخرین همگام‌سازی: ${formatLastSync(snapshot.lastUpdatedAt!!)}", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = Color.White.copy(alpha = 0.55f), modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun CanvasStackBars() {
    val bars = listOf(0.3f, 0.5f, 0.8f, 0.45f)
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.Bottom) {
        bars.forEachIndexed { i, f ->
            Box(
                modifier = Modifier
                    .width(8.dp)
                    .height((12 + 18 * f).dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                        if (i == 2) Brush.verticalGradient(listOf(NeonCyan, NeonViolet)) else Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.18f), Color.White.copy(alpha = 0.08f)))
                    )
            )
        }
    }
}

private fun formatLastSync(millis: Long): String {
    val cal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("Asia/Tehran")).apply { timeInMillis = millis }
    val jd = JalaliDate.fromCalendar(cal)
    val time = String.format(java.util.Locale.US, "%02d:%02d", cal.get(java.util.Calendar.HOUR_OF_DAY), cal.get(java.util.Calendar.MINUTE))
    return "${jd.day} ${jd.monthName()}، ساعت $time"
}
