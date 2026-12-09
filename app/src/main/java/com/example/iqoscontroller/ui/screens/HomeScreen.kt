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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.iqoscontroller.DeviceState
import com.example.iqoscontroller.jalali.JalaliDate
import com.example.iqoscontroller.ui.components.MinimalCard
import com.example.iqoscontroller.ui.components.MinimalHeroBatteryRing
import com.example.iqoscontroller.ui.theme.*
import com.example.iqoscontroller.viewmodel.AppViewModel

@Composable
fun HomeScreen(viewModel: AppViewModel, onNavigateToSensors: () -> Unit, onNavigateToHistory: () -> Unit, onConnectClick: () -> Unit, onDisconnectClick: () -> Unit) {
    val snapshot by viewModel.snapshot.collectAsState()
    val state by viewModel.connectionState.collectAsState()
    val isConnected by viewModel.isConnected.collectAsState()
    val todayJalali = remember { JalaliDate.today() }
    val animationsEnabled by viewModel.settings.animationsEnabledFlow.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Status bar minimal
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("9:41", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onBackground.copy(alpha=0.8f))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.SignalCellularAlt, null, tint = MaterialTheme.colorScheme.onBackground.copy(alpha=0.6f), modifier = Modifier.size(16.dp))
                Icon(Icons.Default.Wifi, null, tint = MaterialTheme.colorScheme.onBackground.copy(alpha=0.6f), modifier=Modifier.size(16.dp))
                Icon(Icons.Default.BatteryFull, null, tint = MaterialTheme.colorScheme.onBackground.copy(alpha=0.6f), modifier=Modifier.size(18.dp))
            }
        }

        // Logo + profile row (mockup)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("IQOS", style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 4.sp, fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onBackground)
                Text("ILUMA", style = MaterialTheme.typography.titleSmall.copy(letterSpacing = 6.sp, fontWeight = FontWeight.Light), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(MaterialTheme.colorScheme.outlineVariant.copy(alpha=0.5f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Person, null, tint = AccentSage, modifier=Modifier.size(18.dp))
            }
        }

        // HERO — dark navy minimal (matches minimal mockup)
        AnimatedVisibility(visible = true, enter = if(animationsEnabled) fadeIn(tween(MotionTokens.DurationLong)) + slideInVertically(tween(MotionTokens.DurationLong)) else fadeIn()) {
            Box(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF0F1B33), Color(0xFF0A1430))))
                    .padding(16.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    // Left: device line outline
                    Box(modifier = Modifier.width(52.dp).height(92.dp).clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha=0.06f)), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(modifier = Modifier.width(28.dp).height(4.dp).clip(RoundedCornerShape(2.dp)).background(Color.White.copy(alpha=0.5f)))
                            Spacer(Modifier.height(12.dp))
                            Box(modifier = Modifier.size(6.dp, 28.dp).clip(RoundedCornerShape(3.dp)).background(Color.White.copy(alpha=0.35f)))
                            Spacer(Modifier.height(12.dp))
                            Text("IQOS", style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.sp, letterSpacing = 1.sp), color = Color.White.copy(alpha=0.35f))
                        }
                    }
                    // Center: 71% ring thin minimal
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        MinimalHeroBatteryRing(percent = snapshot.displayPercent() ?: 71, modifier = Modifier.size(84.dp))
                        Spacer(Modifier.height(4.dp))
                        Text("باتری دستگاه", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = Color.White.copy(alpha=0.62f))
                    }
                    // Right: Persian title
                    Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f).padding(start=12.dp)) {
                        Text("ایکاس شما", style = MaterialTheme.typography.headlineSmall.copy(fontWeight=FontWeight.Bold, fontSize=18.sp), color = Color.White, textAlign = TextAlign.End)
                        Text("آماده است", style = MaterialTheme.typography.headlineSmall.copy(fontWeight=FontWeight.Bold, fontSize=18.sp), color = Color.White, textAlign = TextAlign.End)
                        Spacer(Modifier.height(4.dp))
                        Text("برای یک تجربه بهتر", style = MaterialTheme.typography.labelSmall.copy(fontSize=11.sp), color = Color.White.copy(alpha=0.62f))
                    }
                }
            }
        }

        // Two cards row — تجربه‌های من / وضعیت دستگاه (mockup)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MinimalCard(modifier = Modifier.weight(1f), onClick = onNavigateToHistory) {
                Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(AccentSageLight), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Leaf, null, tint = AccentSage, modifier=Modifier.size(18.dp))
                }
                Spacer(Modifier.height(12.dp))
                Text("تجربه‌های من", style = MaterialTheme.typography.titleSmall.copy(fontWeight=FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(6.dp))
                Text("میزان استفاده، عادت\nو دستاوردهای شما", style = MaterialTheme.typography.labelSmall.copy(fontSize=11.sp, lineHeight=15.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(12.dp))
                Row(modifier=Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) { Text("›", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize=18.sp) }
            }
            MinimalCard(modifier = Modifier.weight(1f), onClick = onNavigateToHistory) {
                Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(Color(0xFFE9E2D6).copy(alpha=0.5f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.BarChart, null, tint = AccentSage, modifier=Modifier.size(18.dp))
                }
                Spacer(Modifier.height(12.dp))
                Text("وضعیت دستگاه", style = MaterialTheme.typography.titleSmall.copy(fontWeight=FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(6.dp))
                Text("میزان باتری، تعداد استفاده\nو جزئیات بیشتر", style = MaterialTheme.typography.labelSmall.copy(fontSize=11.sp, lineHeight=15.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(12.dp))
                Row(modifier=Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) { Text("›", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize=18.sp) }
            }
        }

        // Full width تنظیمات card
        MinimalCard(modifier = Modifier.fillMaxWidth(), onClick = onNavigateToSensors) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier=Modifier.fillMaxWidth()) {
                Column(modifier=Modifier.weight(1f)) {
                    Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(Color(0xFFF2EEE7)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Settings, null, tint = Graphite600, modifier=Modifier.size(18.dp))
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("تنظیمات", style = MaterialTheme.typography.titleSmall.copy(fontWeight=FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                    Text("مدیریت دستگاه، اعلان‌ها\nو تنظیمات شخصی", style = MaterialTheme.typography.labelSmall.copy(fontSize=11.sp, lineHeight=15.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text("›", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize=18.sp)
            }
        }

        // Connection actions (preserve functionality)
        if (!isConnected) {
            Button(onClick = onConnectClick, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = Midnight800)) {
                Icon(Icons.Default.Bluetooth, null, modifier=Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text("جستجو و اتصال")
            }
        } else {
            Row(modifier=Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onDisconnectClick, modifier=Modifier.weight(1f).height(44.dp), shape=RoundedCornerShape(12.dp)) { Text("قطع اتصال") }
                Button(onClick={viewModel.refreshFullSnapshot()}, modifier=Modifier.weight(1f).height(44.dp), shape=RoundedCornerShape(12.dp), colors=ButtonDefaults.buttonColors(containerColor=Midnight800)) { Text("بروزرسانی") }
            }
        }

        // Identity + status
        MinimalCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(modifier=Modifier.size(32.dp).clip(CircleShape).background(Midnight800.copy(alpha=0.08f)), contentAlignment=Alignment.Center){ Text("IQ", color=Midnight800, style=MaterialTheme.typography.labelMedium.copy(fontWeight=FontWeight.Bold)) }
                Column(modifier=Modifier.weight(1f)){
                    Text(snapshot.model.displayName, style=MaterialTheme.typography.titleSmall.copy(fontWeight=FontWeight.Bold), color=MaterialTheme.colorScheme.onSurface)
                    Text(snapshot.address?.let{"آدرس: $it"}?:"آماده اتصال", style=MaterialTheme.typography.labelSmall.copy(fontSize=11.sp), color=MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Surface(shape=RoundedCornerShape(20.dp), color=if(isConnected) StatusSuccessLight else LightSurfaceVariant, border=androidx.compose.foundation.BorderStroke(1.dp, if(isConnected) StatusSuccess.copy(alpha=0.3f) else LightOutline)) {
                    Row(modifier=Modifier.padding(horizontal=10.dp, vertical=6.dp), verticalAlignment=Alignment.CenterVertically, horizontalArrangement=Arrangement.spacedBy(6.dp)){
                        Box(modifier=Modifier.size(8.dp).clip(CircleShape).background(if(isConnected) StatusSuccess else Graphite400))
                        Text(when(state){ DeviceState.READY->"آماده"; DeviceState.CONNECTED->"متصل"; else->"قطع"}, style=MaterialTheme.typography.labelSmall.copy(fontWeight=FontWeight.Bold), color=MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }

        // Footer divider minimal
        Column(modifier=Modifier.fillMaxWidth().padding(vertical=8.dp), horizontalAlignment=Alignment.CenterHorizontally){
            Row(verticalAlignment=Alignment.CenterVertically, horizontalArrangement=Arrangement.spacedBy(12.dp)){
                Box(modifier=Modifier.width(40.dp).height(1.dp).background(LightOutlineVariant))
                Text("IQOS ILUMA", style=MaterialTheme.typography.labelSmall.copy(fontSize=10.sp, letterSpacing=2.sp), color=MaterialTheme.colorScheme.onSurfaceVariant)
                Box(modifier=Modifier.width(40.dp).height(1.dp).background(LightOutlineVariant))
            }
            Spacer(Modifier.height(4.dp))
            Text("آینده بهتر، امروز", style=MaterialTheme.typography.labelSmall.copy(fontSize=11.sp), color=MaterialTheme.colorScheme.onSurfaceVariant)
        }

        if (snapshot.lastUpdatedAt != null) Text("آخرین همگام‌سازی: ${formatLastSync(snapshot.lastUpdatedAt!!)}", style=MaterialTheme.typography.labelSmall.copy(fontSize=11.sp), color=MaterialTheme.colorScheme.onSurfaceVariant, modifier=Modifier.fillMaxWidth(), textAlign=TextAlign.Center)
        Spacer(Modifier.height(8.dp))
    }
}

private fun formatLastSync(millis: Long): String {
    val cal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("Asia/Tehran")).apply{ timeInMillis=millis }
    val jd = JalaliDate.fromCalendar(cal)
    val time = String.format(java.util.Locale.US, "%02d:%02d", cal.get(java.util.Calendar.HOUR_OF_DAY), cal.get(java.util.Calendar.MINUTE))
    return "${jd.day} ${jd.monthName()}، ساعت $time"
}
