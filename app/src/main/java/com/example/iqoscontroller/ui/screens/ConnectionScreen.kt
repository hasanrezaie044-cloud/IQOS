package com.example.iqoscontroller.ui.screens

import android.Manifest
import android.os.Build
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.iqoscontroller.DeviceState
import com.example.iqoscontroller.ui.components.PremiumCard
import com.example.iqoscontroller.ui.components.ScanningAnimation
import com.example.iqoscontroller.ui.components.SignalIndicator
import com.example.iqoscontroller.ui.theme.*
import com.example.iqoscontroller.viewmodel.AppViewModel

@Composable
fun ConnectionScreen(
    viewModel: AppViewModel,
    onRequestPermissions: () -> Unit,
    hasPermissions: Boolean
) {
    val snapshot by viewModel.snapshot.collectAsState()
    val state by viewModel.connectionState.collectAsState()
    val isConnected by viewModel.isConnected.collectAsState()
    val animationsEnabled by viewModel.settings.animationsEnabledFlow.collectAsState()
    val isScanning = state == DeviceState.SCANNING || state == DeviceState.CONNECTING

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("اتصال", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Light), color = MaterialTheme.colorScheme.onBackground)
        Text("مدیریت بلوتوث • وضعیت زنده و قدرت سیگنال", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

        // Visual scanning area
        PremiumCard {
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                ScanningAnimation(
                    isScanning = isScanning,
                    animationsEnabled = animationsEnabled,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = when(state){
                        DeviceState.SCANNING -> "در حال جستجو..."
                        DeviceState.CONNECTING -> "در حال اتصال..."
                        DeviceState.DISCOVERING_SERVICES -> "بررسی سرویس‌ها..."
                        DeviceState.READY -> "متصل و آماده"
                        DeviceState.CONNECTED -> "متصل"
                        DeviceState.DISCONNECTED -> "قطع ارتباط"
                        DeviceState.BUSY -> "در حال تبادل..."
                        DeviceState.ERROR -> "خطا"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = snapshot.address ?: "دستگاه انتخاب نشده",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (isConnected) {
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        SignalIndicator(rssi = snapshot.rssi)
                        Text(snapshot.signalQualityFa() ?: "سیگنال: نامشخص", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Actions
        if (!isConnected) {
            Button(
                onClick = { if (hasPermissions) viewModel.startConnection() else onRequestPermissions() },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Indigo800)
            ) {
                Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (isScanning) "در حال جستجو..." else "جستجوی دستگاه‌های نزدیک")
            }
            if (!hasPermissions) {
                Text("مجوزهای بلوتوث لازم است — درخواست را تأیید کنید", style = MaterialTheme.typography.bodySmall, color = StatusError, modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
            // Saved devices
            val devices = viewModel.registry.getAll()
            if (devices.isNotEmpty()) {
                PremiumCard {
                    Text("دستگاه‌های ذخیره‌شده", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        devices.forEach { dev ->
                            ElevatedCard(
                                onClick = { if (hasPermissions) viewModel.connectToDevice(dev.address) else onRequestPermissions() },
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column {
                                        Text(dev.name, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = MaterialTheme.colorScheme.onSurface)
                                        Text(dev.address, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            Button(
                onClick = { viewModel.disconnect() },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = StatusError)
            ) {
                Icon(Icons.Default.BluetoothDisabled, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("قطع اتصال")
            }
            OutlinedButton(
                onClick = { viewModel.refreshFullSnapshot() },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) { Text("بروزرسانی وضعیت زنده") }
        }

        // Permissions info
        PremiumCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(shape = RoundedCornerShape(10.dp), color = if (hasPermissions) StatusSuccess.copy(alpha = 0.12f) else StatusWarning.copy(alpha = 0.12f)) {
                    Box(modifier = Modifier.size(36.dp), contentAlignment = Alignment.Center) {
                        Icon(if (hasPermissions) Icons.Default.Check else Icons.Default.Warning, contentDescription = null, tint = if (hasPermissions) StatusSuccess else StatusWarning, modifier = Modifier.size(20.dp))
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(if (hasPermissions) "مجوزها کامل است" else "مجوزهای بلوتوث ناقص", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = MaterialTheme.colorScheme.onSurface)
                    Text(if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) "BLUETOOTH_SCAN و BLUETOOTH_CONNECT" else "BLUETOOTH و موقعیت مکانی", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // Troubleshooting — concise, consumer-friendly
        PremiumCard {
            Text("راهنما", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(8.dp))
            Text("• دستگاه را در ۱۰ متری نگه دارید\n• بلوتوث را یک‌بار خاموش/روشن کنید\n• بهینه‌سازی باتری را برای پایداری غیرفعال کنید\n• در اندروید ۱۲+ «دستگاه‌های نزدیک» را تأیید کنید", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 20.sp)
        }

        Spacer(Modifier.height(8.dp))
    }
}
