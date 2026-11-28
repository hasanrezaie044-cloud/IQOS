package com.example.iqoscontroller.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.iqoscontroller.ui.components.*
import com.example.iqoscontroller.ui.theme.*
import com.example.iqoscontroller.viewmodel.AppViewModel

@Composable
fun SensorsScreen(
    viewModel: AppViewModel
) {
    val snapshot by viewModel.snapshot.collectAsState()
    val isConnected by viewModel.isConnected.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "حسگرها",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Light),
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "وضعیت زنده دستگاه — فقط داده‌های واقعی سخت‌افزار",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (!isConnected) {
            PremiumCard {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.size(48.dp).clip(CircleShape).background(Indigo50), contentAlignment = Alignment.Center) {
                        Text("⚪", fontSize = 22.sp)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("دستگاه متصل نیست", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(6.dp))
                    Text("برای مشاهده حسگرها ابتدا از صفحه خانه اتصال را برقرار کنید", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
            }
            return@Column
        }

        // Battery gauges — primary sensor
        PremiumCard {
            SectionHeader(title = "باتری و انرژی", subtitle = "اندازه‌گیری واقعی دستگاه")
            Spacer(Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                CircularBatteryGauge(
                    percent = snapshot.displayPercent(),
                    voltage = snapshot.batteryVolts()?.let { String.format(java.util.Locale.US, "%.2f V", it) },
                    label = "شارژ باتری"
                )
                CircularBatteryGauge(
                    percent = snapshot.estimatedPercentFromVoltage,
                    voltage = snapshot.batteryMillivolts?.let { "$it mV" },
                    label = "تخمین از ولتاژ"
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(
                    onClick = {},
                    label = { Text("ولتاژ: ${snapshot.batteryMillivolts?.let { "$it mV" } ?: "نامشخص"}", style = MaterialTheme.typography.labelSmall) },
                    shape = RoundedCornerShape(20.dp)
                )
                AssistChip(
                    onClick = {},
                    label = { Text(snapshot.signalQualityFa() ?: "سیگنال: نامشخص", style = MaterialTheme.typography.labelSmall) },
                    shape = RoundedCornerShape(20.dp)
                )
            }
        }

        // Device status grid
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PremiumCard(modifier = Modifier.weight(1f)) {
                Text("اتصال", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(StatusSuccess))
                    Text(snapshot.state.displayNameFa, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                }
                Spacer(Modifier.height(6.dp))
                Text(snapshot.transport.displayName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                SignalIndicator(rssi = snapshot.rssi)
            }
            PremiumCard(modifier = Modifier.weight(1f)) {
                Text("سیگنال", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                Text(snapshot.signalQualityFa() ?: "نامشخص", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(6.dp))
                Text(snapshot.rssi?.let { "$it dBm" } ?: "—", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        // Identity & firmware
        PremiumCard {
            SectionHeader(title = "هویت دستگاه", subtitle = "اطلاعات سخت‌افزاری خوانده‌شده")
            Spacer(Modifier.height(12.dp))
            SensorRow(label = "مدل", value = snapshot.model.displayName)
            SensorRow(label = "سازنده", value = snapshot.manufacturer ?: "نامشخص")
            SensorRow(label = "سریال", value = snapshot.serialNumber ?: "نامشخص")
            SensorRow(label = "فریم‌ور بدنه", value = snapshot.stickFirmware ?: "نامشخص")
            SensorRow(label = "فریم‌ور هولدر", value = snapshot.holderFirmware ?: "نامشخص")
            SensorRow(label = "نسخه سخت‌افزار", value = snapshot.hardwareRevision ?: "نامشخص")
        }

        // Telemetry
        PremiumCard {
            SectionHeader(title = "تلـه‌متری مصرف", subtitle = "داده‌های ثبت‌شده در حافظه دستگاه")
            Spacer(Modifier.height(12.dp))
            SensorRow(label = "مجموع پاف عمر", value = snapshot.lifetimePuffCount?.toString() ?: "نامشخص")
            SensorRow(label = "روزهای در سرویس", value = snapshot.daysUsed?.let { "$it روز" } ?: "نامشخص")
            SensorRow(label = "ولتاژ لحظه‌ای", value = snapshot.batteryMillivolts?.let { "$it میلی‌ولت" } ?: "نامشخص")
            SensorRow(label = "درصد تخمینی", value = snapshot.estimatedPercentFromVoltage?.let { "$it٪" } ?: "نامشخص")
        }

        // Settings read from device
        PremiumCard {
            SectionHeader(title = "تنظیمات دستگاه", subtitle = "مقادیر خوانده‌شده، نه تخمینی")
            Spacer(Modifier.height(12.dp))
            SensorRow(label = "روشنایی LED", value = when(snapshot.brightnessHigh){ true -> "زیاد" ; false -> "کم" ; null -> "نامشخص" })
            SensorRow(label = "فلکس‌پاف", value = boolFa(snapshot.flexPuffEnabled))
            SensorRow(label = "فلکس‌باتری", value = when(snapshot.flexBatteryEco){ true -> "اکو" ; false -> "پرفورمنس" ; null -> "نامشخص" })
            SensorRow(label = "حالت توقف", value = boolFa(snapshot.pauseModeEnabled))
            SensorRow(label = "روشن خودکار", value = boolFa(snapshot.autoStartEnabled))
            SensorRow(label = "ژست هوشمند", value = boolFa(snapshot.smartGestureEnabled))
        }

        // Protocol health — minimal, not debug heavy
        PremiumCard {
            Text("سلامت ارتباط", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(8.dp))
            Text("فریم‌های دریافتی: ${snapshot.framesReceived} • رمزگشایی: ${snapshot.framesDecoded} • ناشناخته: ${snapshot.framesUnknown}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (snapshot.lastUpdatedAt != null) {
                Spacer(Modifier.height(6.dp))
                Text("آخرین بروزرسانی: ${formatTime(snapshot.lastUpdatedAt!!)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun SensorRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = MaterialTheme.colorScheme.onSurface)
    }
    DividerPremium(modifier = Modifier.padding(vertical = 2.dp))
}

private fun boolFa(v: Boolean?): String = when(v){ true -> "روشن" ; false -> "خاموش" ; null -> "نامشخص" }
private fun formatTime(millis: Long): String {
    val cal = java.util.Calendar.getInstance().apply { timeInMillis = millis }
    return String.format(java.util.Locale.US, "%02d:%02d", cal.get(java.util.Calendar.HOUR_OF_DAY), cal.get(java.util.Calendar.MINUTE))
}
