package com.example.iqoscontroller.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.tween
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.iqoscontroller.DeviceState
import com.example.iqoscontroller.jalali.JalaliDate
import com.example.iqoscontroller.ui.components.*
import com.example.iqoscontroller.ui.theme.*
import com.example.iqoscontroller.viewmodel.AppViewModel

@Composable
fun HomeScreen(
    viewModel: AppViewModel,
    onNavigateToSensors: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onConnectClick: () -> Unit,
    onDisconnectClick: () -> Unit
) {
    val snapshot by viewModel.snapshot.collectAsState()
    val state by viewModel.connectionState.collectAsState()
    val isConnected by viewModel.isConnected.collectAsState()
    val stats by viewModel.usageStats.collectAsState()
    val animationsEnabled by viewModel.settings.animationsEnabledFlow.collectAsState()
    val todayStr = rememberTodayJalali()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .then(if (animationsEnabled) Modifier.animateContentSize() else Modifier),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top greeting
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "سلام، خوش آمدید",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "ایکاس شما آماده است",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Light),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            StatusPill(
                text = when (state) {
                    DeviceState.READY -> "آماده"
                    DeviceState.CONNECTED -> "متصل"
                    DeviceState.CONNECTING, DeviceState.SCANNING, DeviceState.DISCOVERING_SERVICES -> "در حال اتصال"
                    DeviceState.BUSY -> "مشغول"
                    DeviceState.ERROR -> "خطا"
                    DeviceState.DISCONNECTED -> "قطع"
                },
                color = when (state) {
                    DeviceState.READY, DeviceState.CONNECTED -> StatusSuccess
                    DeviceState.ERROR -> StatusError
                    DeviceState.DISCONNECTED -> Graphite400
                    else -> Indigo500
                }
            )
        }

        // Hero device illustration with status
        if (animationsEnabled) {
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(tween(420)) + slideInVertically(tween(420)) { it / 12 }
            ) {
                DeviceHeroIllustration(
                    batteryPercent = snapshot.displayPercent(),
                    isConnected = isConnected,
                    animationsEnabled = true
                )
            }
        } else {
            DeviceHeroIllustration(
                batteryPercent = snapshot.displayPercent(),
                isConnected = isConnected,
                animationsEnabled = false
            )
        }

        // Connection action
        if (!isConnected) {
            ElevatedButton(
                onClick = onConnectClick,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.elevatedButtonColors(containerColor = Indigo800, contentColor = Color.White)
            ) {
                Icon(Icons.Default.Bluetooth, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("جستجو و اتصال به دستگاه", style = MaterialTheme.typography.titleSmall)
            }
            Text(
                text = "برای مشاهده وضعیت زنده، دستگاه IQOS خود را نزدیک نگه دارید",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        } else {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onDisconnectClick,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("قطع اتصال", style = MaterialTheme.typography.labelMedium)
                }
                Button(
                    onClick = { viewModel.refreshFullSnapshot() },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Indigo800)
                ) {
                    Text("بروزرسانی", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        // Device identity
        PremiumCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier.size(44.dp).clip(CircleShape).background(Indigo50),
                    contentAlignment = Alignment.Center
                ) {
                    Text("IQ", color = Indigo800, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = snapshot.model.displayName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = snapshot.address?.let { "آدرس: $it" } ?: "مدل: ${snapshot.model.displayName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                SignalIndicator(rssi = snapshot.rssi)
            }
            if (snapshot.serialNumber != null || snapshot.firmwareRevision != null) {
                Spacer(Modifier.height(12.dp))
                DividerPremium()
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("سریال", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(snapshot.serialNumber ?: "—", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("فریم‌ور", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(snapshot.stickFirmware ?: snapshot.firmwareRevision ?: "—", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }

        // Quick stats grid
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricCard(
                label = "امروز",
                value = JalaliDate.toPersianDigits(stats.todayPuffs.toString()),
                subValue = "ترا • ${todayStr}",
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                label = "این هفته",
                value = JalaliDate.toPersianDigits(stats.weekPuffs.toString()),
                subValue = "ترا",
                modifier = Modifier.weight(1f)
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricCard(
                label = "کل عمر",
                value = snapshot.lifetimePuffCount?.let { JalaliDate.toPersianDigits(it.toString()) } ?: "—",
                subValue = "از حافظه دستگاه",
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                label = "روزهای سرویس",
                value = snapshot.daysUsed?.let { JalaliDate.toPersianDigits(it.toString()) + " روز" } ?: "—",
                subValue = "کارکرد",
                modifier = Modifier.weight(1f)
            )
        }

        // Actions
        SectionHeader(title = "دسترسی سریع", subtitle = "مدیریت هوشمند دستگاه")
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ElevatedCard(
                onClick = onNavigateToSensors,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(Indigo50), contentAlignment = Alignment.Center) {
                        Text("◐", color = Indigo700, fontSize = 18.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("حسگرها", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                    Text("وضعیت زنده", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            ElevatedCard(
                onClick = onNavigateToHistory,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(Stone200), contentAlignment = Alignment.Center) {
                        Text("▦", color = Stone600, fontSize = 18.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("تاریخچه", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                    Text("تقویم جلالی", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // Last sync
        if (snapshot.lastUpdatedAt != null) {
            Text(
                text = "آخرین همگام‌سازی: ${formatLastSync(snapshot.lastUpdatedAt!!)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }

        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun rememberTodayJalali(): String {
    val j = JalaliDate.today()
    return "${j.day} ${j.monthName()}"
}

private fun formatLastSync(millis: Long): String {
    val cal = java.util.Calendar.getInstance().apply { timeInMillis = millis }
    val jd = JalaliDate.fromCalendar(cal)
    val time = String.format(java.util.Locale.US, "%02d:%02d", cal.get(java.util.Calendar.HOUR_OF_DAY), cal.get(java.util.Calendar.MINUTE))
    return "${jd.day} ${jd.monthName()}، ساعت $time"
}
