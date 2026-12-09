package com.example.iqoscontroller.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import com.example.iqoscontroller.CommandResult
import com.example.iqoscontroller.IqosCapability
import com.example.iqoscontroller.ui.components.*
import com.example.iqoscontroller.ui.theme.*
import com.example.iqoscontroller.viewmodel.AppViewModel
import kotlinx.coroutines.delay

@Composable
fun SensorsScreen(viewModel: AppViewModel) {
    val snapshot by viewModel.snapshot.collectAsState()
    val isConnected by viewModel.isConnected.collectAsState()
    val pendingOps by viewModel.pendingOperations.collectAsState()
    val lastResult by viewModel.lastCommandResult.collectAsState()
    val lastError by viewModel.lastError.collectAsState()

    LaunchedEffect(lastResult) { if (lastResult != null) { delay(4000); viewModel.clearLastResult() } }
    LaunchedEffect(lastError) { if (lastError != null) { delay(4000); viewModel.clearLastResult() } }

    Column(
        modifier = Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF050A1F), Color(0xFF070B1E))))
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("کنترل دستگاه IQOS", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                Text("وضعیت دستگاه", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = Color.White.copy(alpha = 0.6f))
            }
            Box(modifier = Modifier.size(28.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.08f)), contentAlignment = Alignment.Center) {
                Text("⚙", color = Color.White, fontSize = 14.sp)
            }
        }

        // Banner result
        if (lastResult != null || lastError != null) {
            val result = lastResult
            val color = when (result?.status) { CommandResult.Status.CONFIRMED -> StatusSuccess; CommandResult.Status.SENT_UNVERIFIABLE -> NeonCyan; else -> StatusError }
            val msg = result?.messageFa() ?: lastError ?: ""
            GlassCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(modifier = Modifier.size(28.dp).clip(CircleShape).background(color.copy(alpha = 0.18f)), contentAlignment = Alignment.Center) { Text(if (result?.isSuccess==true) "✓" else "!", color = color, fontWeight = FontWeight.Bold) }
                    Column(modifier = Modifier.weight(1f)) { Text(msg, style = MaterialTheme.typography.bodySmall, color = Color.White) }
                    TextButton(onClick = { viewModel.clearLastResult() }) { Text("بستن", color = color) }
                }
            }
        }

        if (!isConnected) {
            GlassCard {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Box(modifier = Modifier.size(56.dp).clip(CircleShape).background(NeonCyan.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) { Text("◉", color = NeonCyan, fontSize = 22.sp) }
                    Spacer(Modifier.height(10.dp))
                    Text("دستگاه متصل نیست", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                    Text("برای کنترل، از خانه اتصال را برقرار کنید", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.6f))
                }
            }
            return@Column
        }

        // Status card with neon ring — matches mockup
        GlassCard {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("وضعیت دستگاه", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.6f))
                    Text("سلامت از نرم‌افزار", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = NeonCyan)
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(StatusSuccess))
                        Text("وضعیت عالی", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                    }
                }
                Box(contentAlignment = Alignment.Center) {
                    NeonBatteryRing(percent = snapshot.displayPercent() ?: 75, modifier = Modifier.size(84.dp))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${snapshot.displayPercent() ?: 75}%", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                        Text("سلامت", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = Color.White.copy(alpha = 0.6f))
                    }
                }
            }
        }

        // Performance settings segmented
        GlassCard {
            Text("تنظیمات عملکرد", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
            Spacer(Modifier.height(10.dp))
            val isEco = snapshot.flexBatteryEco
            Row(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0xFF0B1028)).padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(if (isEco==true) Color.White else Color.Transparent).padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                    Text("اکو", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = if(isEco==true) Color.Black else Color.White.copy(alpha=0.7f))
                }
                Box(modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(
                    if (isEco==false) Brush.horizontalGradient(listOf(NeonCyan, NeonViolet)) else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                ).padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                    Text("پرفورمنس", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                SelectorMini(label = "اکو", sub = "صرفه‌جویی", selected = isEco==true, onClick = { viewModel.setFlexBattery(true) })
                SelectorMini(label = "پرفورمنس", sub = "قدرت", selected = isEco==false, onClick = { viewModel.setFlexBattery(false) })
            }
            if (isEco==null) Text("نامشخص — ابتدا بروزرسانی کنید", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha=0.5f), modifier = Modifier.padding(top=6.dp))
        }

        // Toggles — glass rows
        DarkToggleRow(title = "حالت خیره", value = snapshot.flexPuffEnabled, pending = pendingOps.contains("FlexPuff"), supported = snapshot.model.supports(IqosCapability.FLEX_PUFF), onToggle = { viewModel.setFlexPuff(it) })
        DarkToggleRow(title = "حرارت سریع", value = snapshot.autoStartEnabled, pending = pendingOps.contains("AutoStart"), supported = snapshot.model.supports(IqosCapability.AUTO_START), onToggle = { viewModel.setAutoStart(it) })
        DarkToggleRow(title = "نوریپردازی", value = snapshot.pauseModeEnabled, pending = pendingOps.contains("PauseMode"), supported = snapshot.model.supports(IqosCapability.PAUSE_MODE), onToggle = { viewModel.setPauseMode(it) })
        DarkToggleRow(title = "روشنایی LED", value = snapshot.brightnessHigh, pending = pendingOps.contains("Brightness"), supported = snapshot.model.supports(IqosCapability.BRIGHTNESS), onToggle = { viewModel.setBrightness(it) })

        // Vibration expanded
        GlassCard {
            Text("بازخورد لرزشی", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
            Spacer(Modifier.height(8.dp))
            DarkSwitchRow(label = "شروع گرم‌شدن", value = snapshot.vibrateOnHeatingStart, onChange = { v-> viewModel.setVibrationSettings(v, snapshot.vibrateOnStartingToUse?:false, snapshot.vibrateOnPuffEnd?:false, snapshot.vibrateOnManualStop?:false, snapshot.vibrateOnChargeStart) })
            DarkSwitchRow(label = "آماده برای مصرف", value = snapshot.vibrateOnStartingToUse, onChange = { v-> viewModel.setVibrationSettings(snapshot.vibrateOnHeatingStart?:false, v, snapshot.vibrateOnPuffEnd?:false, snapshot.vibrateOnManualStop?:false, snapshot.vibrateOnChargeStart) })
            DarkSwitchRow(label = "نزدیک پایان", value = snapshot.vibrateOnPuffEnd, onChange = { v-> viewModel.setVibrationSettings(snapshot.vibrateOnHeatingStart?:false, snapshot.vibrateOnStartingToUse?:false, v, snapshot.vibrateOnManualStop?:false, snapshot.vibrateOnChargeStart) })
        }

        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun SelectorMini(label: String, sub: String, selected: Boolean, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = RoundedCornerShape(12.dp), color = if(selected) Color.White.copy(alpha=0.12f) else Color.Transparent, border = androidx.compose.foundation.BorderStroke(1.dp, if(selected) NeonCyan.copy(alpha=0.5f) else Color.White.copy(alpha=0.08f))) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
            Text(sub, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = Color.White.copy(alpha=0.6f))
        }
    }
}

@Composable
private fun DarkToggleRow(title: String, value: Boolean?, pending: Boolean, supported: Boolean, onToggle: (Boolean)->Unit) {
    GlassCard {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text(title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                Text(if(!supported) "پشتیبانی نمی‌شود" else if(value==true) "روشن" else if(value==false) "خاموش" else "نامشخص", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha=0.6f))
            }
            Switch(checked = value==true, onCheckedChange = onToggle, enabled = supported && !pending, colors = SwitchDefaults.colors(checkedTrackColor = NeonCyan, checkedThumbColor = Color.White, uncheckedTrackColor = Color.White.copy(alpha=0.12f), uncheckedThumbColor = Color.White))
        }
    }
}

@Composable
private fun DarkSwitchRow(label: String, value: Boolean?, onChange: (Boolean)->Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Color.White)
        Switch(checked = value==true, onCheckedChange = onChange, modifier = Modifier.size(40.dp, 22.dp), colors = SwitchDefaults.colors(checkedTrackColor = NeonCyan, checkedThumbColor = Color.White, uncheckedTrackColor = Color.White.copy(alpha=0.12f)))
    }
}
