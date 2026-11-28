package com.example.iqoscontroller.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.iqoscontroller.CommandResult
import com.example.iqoscontroller.IqosCapability
import com.example.iqoscontroller.IqosDeviceModel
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
    val animationsEnabled by viewModel.settings.animationsEnabledFlow.collectAsState()

    // Auto-clear result after 4s
    LaunchedEffect(lastResult) {
        if (lastResult != null) {
            delay(4000)
            viewModel.clearLastResult()
        }
    }
    LaunchedEffect(lastError) {
        if (lastError != null) {
            delay(4000)
            viewModel.clearLastResult()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header — sophisticated
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "مدیریت دستگاه",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraLight, letterSpacing = 0.2.sp),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "کنترل‌های واقعی — فقط داده‌های سخت‌افزار • تأیید شده توسط دستگاه",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Result banner — distinguish sent/confirmed/not confirmed
        AnimatedVisibility(
            visible = lastResult != null || lastError != null,
            enter = if (animationsEnabled) fadeIn(spring()) + slideInVertically(spring()) else fadeIn(),
            exit = fadeOut()
        ) {
            val result = lastResult
            val isSuccess = result?.isSuccess == true
            val color = when (result?.status) {
                CommandResult.Status.CONFIRMED -> StatusSuccess
                CommandResult.Status.SENT_UNVERIFIABLE -> Indigo500
                CommandResult.Status.REJECTED, CommandResult.Status.TIMEOUT, CommandResult.Status.NOT_CONNECTED, CommandResult.Status.UNSUPPORTED -> StatusError
                else -> if (lastError != null) StatusError else Indigo500
            }
            val message = result?.messageFa() ?: lastError ?: ""
            val stateLabel = when (result?.status) {
                CommandResult.Status.CONFIRMED -> "تأیید شد ✓"
                CommandResult.Status.SENT_UNVERIFIABLE -> "ارسال شد — بدون تأیید"
                CommandResult.Status.REJECTED -> "رد شد"
                CommandResult.Status.TIMEOUT -> "پاسخ نداد"
                CommandResult.Status.UNSUPPORTED -> "پشتیبانی نمی‌شود"
                CommandResult.Status.NOT_CONNECTED -> "اتصال لازم است"
                else -> ""
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = color.copy(alpha = 0.12f),
                border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.22f))
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(modifier = Modifier.size(28.dp).clip(CircleShape).background(color.copy(alpha = 0.18f)), contentAlignment = Alignment.Center) {
                        Text(if (isSuccess) "✓" else "!", color = color, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        if (stateLabel.isNotEmpty()) Text(stateLabel, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = color)
                        Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                    TextButton(onClick = { viewModel.clearLastResult() }) { Text("بستن", style = MaterialTheme.typography.labelSmall, color = color) }
                }
            }
        }

        if (!isConnected) {
            // Not connected state — elegant
            PremiumCard {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Box(modifier = Modifier.size(64.dp).clip(CircleShape).background(Midnight800.copy(alpha = 0.08f)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.BluetoothDisabled, contentDescription = null, tint = Graphite500, modifier = Modifier.size(32.dp))
                    }
                    Spacer(Modifier.height(14.dp))
                    Text("دستگاه متصل نیست", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(6.dp))
                    Text("برای کنترل تنظیمات، اتصال بلوتوث را از خانه برقرار کنید", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(12.dp))
                    AssistChip(onClick = { }, label = { Text("فقط تنظیمات ذخیره‌شده در دستگاه قابل تغییر است", style = MaterialTheme.typography.labelSmall) })
                }
            }
            // Show model capabilities even when disconnected for education
            CapabilityPreviewCard(deviceModel = snapshot.model)
            return@Column
        }

        // ── LIVE DEVICE INFORMATION ──
        SectionHeaderWithIcon(icon = "◉", title = "اطلاعات زنده", subtitle = "خوانده‌شده از سخت‌افزار — بدون تخمین ساختگی")

        // Battery — single premium gauge (avoid duplication)
        PremiumCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("باتری و انرژی", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface)
                StatusPill(
                    text = if (snapshot.displayPercent() != null) "${snapshot.displayPercent()}٪" else "نامشخص",
                    color = when {
                        (snapshot.displayPercent() ?: 0) > 60 -> StatusSuccess
                        (snapshot.displayPercent() ?: 0) > 25 -> StatusWarning
                        else -> StatusError
                    }
                )
            }
            Spacer(Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                CircularBatteryGauge(
                    percent = snapshot.displayPercent(),
                    voltage = snapshot.batteryVolts()?.let { String.format(java.util.Locale.US, "%.2f V", it) },
                    label = "شارژ باتری",
                    animationsEnabled = animationsEnabled
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoChip(label = "ولتاژ", value = snapshot.batteryMillivolts?.let { "$it mV" } ?: "نامشخص")
                InfoChip(label = "تخمین ولتاژ", value = snapshot.estimatedPercentFromVoltage?.let { "$it٪" } ?: "نامشخص")
                InfoChip(label = "سیگنال", value = snapshot.signalQualityFa()?.split(" ")?.firstOrNull() ?: "نامشخص")
            }
            Spacer(Modifier.height(8.dp))
            Text("درصد اصلی از دستگاه خوانده می‌شود؛ تخمین ولتاژ فقط برای مقایسه است", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
        }

        // Connection & Model & Holder
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PremiumCard(modifier = Modifier.weight(1f)) {
                Text("اتصال", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AnimatedPulseDot(connected = true, animationsEnabled = animationsEnabled)
                    Text(snapshot.state.displayNameFa, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                }
                Spacer(Modifier.height(6.dp))
                Text(snapshot.transport.displayName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                SignalIndicator(rssi = snapshot.rssi)
                Text(snapshot.rssi?.let { "$it dBm" } ?: "—", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            PremiumCard(modifier = Modifier.weight(1f)) {
                Text("مدل دستگاه", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                Text(snapshot.model.displayNameFa, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(6.dp))
                Text(if (snapshot.model.supportsHolderFeatures()) "هولدر + پاکت شارژر" else "تک‌قطعه (ONE)", style = MaterialTheme.typography.bodySmall, color = Indigo700)
                Spacer(Modifier.height(6.dp))
                Text(snapshot.modelNumber ?: "شماره: نامشخص", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        // Firmware & Telemetry — when available
        PremiumCard {
            SectionHeader(title = "هویت و فریم‌ور", subtitle = "فقط فیلدهای خوانده‌شده نمایش داده می‌شود")
            Spacer(Modifier.height(12.dp))
            ElegantInfoRow(label = "فریم‌ور بدنه", value = snapshot.stickFirmware)
            ElegantInfoRow(label = "فریم‌ور هولدر", value = snapshot.holderFirmware)
            ElegantInfoRow(label = "نسخه GATT", value = snapshot.firmwareRevision ?: snapshot.softwareRevision)
            ElegantInfoRow(label = "سریال", value = snapshot.serialNumber)
            ElegantInfoRow(label = "سخت‌افزار", value = snapshot.hardwareRevision)
            ElegantInfoRow(label = "پاف عمر", value = snapshot.lifetimePuffCount?.toString())
            ElegantInfoRow(label = "روزهای سرویس", value = snapshot.daysUsed?.let { "$it روز" })
        }

        // ── CONFIGURABLE DEVICE SETTINGS ──
        SectionHeaderWithIcon(icon = "⚙", title = "تنظیمات قابل کنترل", subtitle = "تغییر واقعی — تأیید شده توسط دستگاه")

        // FlexBattery Eco/Performance
        ControlCard(
            title = "فلکس‌باتری",
            subtitle = "تعادل عمر باتری و عملکرد",
            icon = "◐",
            isPending = pendingOps.contains("FlexBattery"),
            supported = snapshot.model.supports(IqosCapability.FLEX_BATTERY),
            unsupportedReason = if (!snapshot.model.supports(IqosCapability.FLEX_BATTERY)) "فقط ILUMA i / i PRIME" else null,
            animationsEnabled = animationsEnabled
        ) {
            val isEco = snapshot.flexBatteryEco
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                SelectorPill(
                    label = "اکو",
                    sub = "صرفه‌جویی",
                    selected = isEco == true,
                    enabled = snapshot.model.supports(IqosCapability.FLEX_BATTERY),
                    pending = pendingOps.contains("FlexBattery"),
                    onClick = { viewModel.setFlexBattery(true) },
                    modifier = Modifier.weight(1f)
                )
                SelectorPill(
                    label = "پرفورمنس",
                    sub = "قدرت",
                    selected = isEco == false,
                    enabled = snapshot.model.supports(IqosCapability.FLEX_BATTERY),
                    pending = pendingOps.contains("FlexBattery"),
                    onClick = { viewModel.setFlexBattery(false) },
                    modifier = Modifier.weight(1f)
                )
            }
            if (isEco == null) Text("وضعیت فعلی: نامشخص — ابتدا بروزرسانی کنید", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
        }

        // FlexPuff
        ToggleControlCard(
            title = "فلکس‌پاف",
            subtitle = "پاف‌های انعطاف‌پذیر",
            value = snapshot.flexPuffEnabled,
            pending = pendingOps.contains("FlexPuff"),
            supported = snapshot.model.supports(IqosCapability.FLEX_PUFF),
            unsupportedReason = "فقط ILUMA i / i PRIME",
            animationsEnabled = animationsEnabled,
            onToggle = { viewModel.setFlexPuff(it) }
        )

        // AutoStart
        ToggleControlCard(
            title = "شروع خودکار",
            subtitle = "شروع با برداشتن هولدر",
            value = snapshot.autoStartEnabled,
            pending = pendingOps.contains("AutoStart"),
            supported = snapshot.model.supports(IqosCapability.AUTO_START),
            unsupportedReason = "فقط ILUMA i خانواده",
            animationsEnabled = animationsEnabled,
            onToggle = { viewModel.setAutoStart(it) }
        )

        // Pause Mode
        ToggleControlCard(
            title = "حالت توقف",
            subtitle = "توقف موقت جلسه",
            value = snapshot.pauseModeEnabled,
            pending = pendingOps.contains("PauseMode"),
            supported = snapshot.model.supports(IqosCapability.PAUSE_MODE),
            unsupportedReason = "فقط ILUMA i / i PRIME",
            animationsEnabled = animationsEnabled,
            onToggle = { viewModel.setPauseMode(it) }
        )

        // Smart Gesture
        ToggleControlCard(
            title = "ژست هوشمند",
            subtitle = "کنترل حرکتی",
            value = snapshot.smartGestureEnabled,
            pending = pendingOps.contains("SmartGesture"),
            supported = snapshot.model.supports(IqosCapability.SMART_GESTURE),
            unsupportedReason = "در ILUMA ONE / ILUMA خانواده",
            animationsEnabled = animationsEnabled,
            onToggle = { viewModel.setSmartGesture(it) }
        )

        // LED Brightness High/Low selector
        ControlCard(
            title = "روشنایی LED",
            subtitle = "نمایشگر دستگاه",
            icon = "☀",
            isPending = pendingOps.contains("Brightness"),
            supported = snapshot.model.supports(IqosCapability.BRIGHTNESS),
            unsupportedReason = null,
            animationsEnabled = animationsEnabled
        ) {
            val high = snapshot.brightnessHigh
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                SelectorPill(label = "زیاد", sub = "روشن", selected = high == true, enabled = true, pending = pendingOps.contains("Brightness"), onClick = { viewModel.setBrightness(true) }, modifier = Modifier.weight(1f))
                SelectorPill(label = "کم", sub = "ملایم", selected = high == false, enabled = true, pending = pendingOps.contains("Brightness"), onClick = { viewModel.setBrightness(false) }, modifier = Modifier.weight(1f))
            }
        }

        // Vibration feedback — individual controls
        ControlCard(
            title = "بازخورد لرزشی",
            subtitle = "رویدادهای لرزش — هر کدام جداگانه",
            icon = "〰",
            isPending = pendingOps.contains("VibrationSettings"),
            supported = snapshot.model.supports(IqosCapability.VIBRATION),
            unsupportedReason = null,
            animationsEnabled = animationsEnabled
        ) {
            VibrationToggleRow(label = "شروع گرم‌شدن", value = snapshot.vibrateOnHeatingStart, pending = pendingOps.contains("VibrationSettings"), onChange = { v ->
                viewModel.setVibrationSettings(v, snapshot.vibrateOnStartingToUse ?: false, snapshot.vibrateOnPuffEnd ?: false, snapshot.vibrateOnManualStop ?: false, snapshot.vibrateOnChargeStart)
            })
            VibrationToggleRow(label = "آماده برای مصرف", value = snapshot.vibrateOnStartingToUse, pending = pendingOps.contains("VibrationSettings"), onChange = { v ->
                viewModel.setVibrationSettings(snapshot.vibrateOnHeatingStart ?: false, v, snapshot.vibrateOnPuffEnd ?: false, snapshot.vibrateOnManualStop ?: false, snapshot.vibrateOnChargeStart)
            })
            VibrationToggleRow(label = "نزدیک پایان پاف", value = snapshot.vibrateOnPuffEnd, pending = pendingOps.contains("VibrationSettings"), onChange = { v ->
                viewModel.setVibrationSettings(snapshot.vibrateOnHeatingStart ?: false, snapshot.vibrateOnStartingToUse ?: false, v, snapshot.vibrateOnManualStop ?: false, snapshot.vibrateOnChargeStart)
            })
            VibrationToggleRow(label = "خاتمه دستی", value = snapshot.vibrateOnManualStop, pending = pendingOps.contains("VibrationSettings"), onChange = { v ->
                viewModel.setVibrationSettings(snapshot.vibrateOnHeatingStart ?: false, snapshot.vibrateOnStartingToUse ?: false, snapshot.vibrateOnPuffEnd ?: false, v, snapshot.vibrateOnChargeStart)
            })
            if (snapshot.model.supportsChargeStartVibration()) {
                DividerPremium(modifier = Modifier.padding(vertical = 8.dp))
                Text("فقط مدل‌های هولدردار", style = MaterialTheme.typography.labelSmall, color = Indigo700)
                VibrationToggleRow(label = "شروع شارژ", value = snapshot.vibrateOnChargeStart, pending = pendingOps.contains("VibrationSettings"), onChange = { v ->
                    viewModel.setVibrationSettings(snapshot.vibrateOnHeatingStart ?: false, snapshot.vibrateOnStartingToUse ?: false, snapshot.vibrateOnPuffEnd ?: false, snapshot.vibrateOnManualStop ?: false, v)
                })
            } else if (snapshot.model != IqosDeviceModel.UNKNOWN) {
                Text("لرزش شروع شارژ در این مدل وجود ندارد", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
            }
        }

        // Find My Device — action buttons
        ControlCard(
            title = "پیدا کردن دستگاه",
            subtitle = "لرزش فیزیکی — نتیجه را می‌شنوید",
            icon = "◎",
            isPending = pendingOps.contains("FindMyDevice"),
            supported = snapshot.model.supports(IqosCapability.VIBRATION),
            unsupportedReason = null,
            animationsEnabled = animationsEnabled
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { viewModel.setVibrationBurst(true) },
                    enabled = !pendingOps.contains("FindMyDevice"),
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Midnight800)
                ) {
                    if (pendingOps.contains("FindMyDevice")) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White) else Text("شروع لرزش")
                }
                OutlinedButton(
                    onClick = { viewModel.setVibrationBurst(false) },
                    enabled = !pendingOps.contains("FindMyDevice"),
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) { Text("توقف") }
            }
            Text("این عملیات حالت قابل خواندن ندارد — نتیجه را با شنیدن تأیید کنید", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, modifier = Modifier.padding(top = 6.dp))
        }

        // Device Lock
        ControlCard(
            title = "قفل دستگاه",
            subtitle = "جلوگیری از استفاده غیرمجاز",
            icon = "🔒",
            isPending = pendingOps.contains("DeviceLock"),
            supported = snapshot.model.supports(IqosCapability.DEVICE_LOCK),
            unsupportedReason = if (snapshot.model == IqosDeviceModel.UNKNOWN) "مدل شناسایی نشده" else null,
            animationsEnabled = animationsEnabled
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { viewModel.setDeviceLock(true) },
                    enabled = !pendingOps.contains("DeviceLock"),
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StatusError)
                ) { Text("قفل") }
                OutlinedButton(
                    onClick = { viewModel.setDeviceLock(false) },
                    enabled = !pendingOps.contains("DeviceLock"),
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) { Text("بازکردن") }
            }
            Text("قفل وضعیت قابل خواندن ندارد — «ارسال شد» به معنای تأیید نهایی نیست", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, modifier = Modifier.padding(top = 6.dp))
        }

        Spacer(Modifier.height(8.dp))
    }
}

// Helpers

@Composable
private fun SectionHeaderWithIcon(icon: String, title: String, subtitle: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(Midnight800), contentAlignment = Alignment.Center) {
            Text(icon, color = Color.White, fontSize = 14.sp)
        }
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onBackground)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ControlCard(
    title: String,
    subtitle: String,
    icon: String,
    isPending: Boolean,
    supported: Boolean,
    unsupportedReason: String?,
    animationsEnabled: Boolean,
    content: @Composable ColumnScope.() -> Unit
) {
    PremiumCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(Midnight800.copy(alpha = 0.08f)), contentAlignment = Alignment.Center) {
                Text(icon, fontSize = 16.sp)
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface)
                    if (isPending) {
                        CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = Indigo600)
                    }
                }
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (!supported) {
            Spacer(Modifier.height(10.dp))
            Surface(shape = RoundedCornerShape(10.dp), color = StatusWarning.copy(alpha = 0.12f)) {
                Text("پشتیبانی نمی‌شود" + (unsupportedReason?.let { " — $it" } ?: ""), style = MaterialTheme.typography.labelSmall, color = StatusWarning, modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp))
            }
            return@PremiumCard
        }
        Spacer(Modifier.height(14.dp))
        content()
    }
}

@Composable
private fun ToggleControlCard(
    title: String,
    subtitle: String,
    value: Boolean?,
    pending: Boolean,
    supported: Boolean,
    unsupportedReason: String?,
    animationsEnabled: Boolean,
    onToggle: (Boolean) -> Unit
) {
    ControlCard(title = title, subtitle = subtitle, icon = "●", isPending = pending, supported = supported, unsupportedReason = unsupportedReason, animationsEnabled = animationsEnabled) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text(if (value == true) "روشن" else if (value == false) "خاموش" else "نامشخص", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = MaterialTheme.colorScheme.onSurface)
                Text("وضعیت فعلی از دستگاه", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            val checked = value == true
            val scale by animateFloatAsState(targetValue = if (pending) 0.92f else 1f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 400f), label = "toggleScale")
            Switch(
                checked = checked,
                onCheckedChange = { onToggle(it) },
                enabled = !pending && supported,
                modifier = Modifier.scale(scale),
                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Midnight800, uncheckedThumbColor = Color.White, uncheckedTrackColor = Graphite400)
            )
        }
    }
}

@Composable
private fun SelectorPill(
    label: String,
    sub: String,
    selected: Boolean,
    enabled: Boolean,
    pending: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        enabled = enabled && !pending,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) Midnight800 else MaterialTheme.colorScheme.surfaceVariant,
        border = if (selected) null else androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (pending && selected) CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 2.dp, color = Color.White)
            Column {
                Text(label, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface)
                Text(sub, style = MaterialTheme.typography.labelSmall, color = if (selected) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun VibrationToggleRow(label: String, value: Boolean?, pending: Boolean, onChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
        Switch(checked = value == true, onCheckedChange = onChange, enabled = !pending, modifier = Modifier.scale(0.85f))
    }
}

@Composable
private fun ElegantInfoRow(label: String, value: String?) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value?.takeIf { it.isNotBlank() } ?: "نامشخص", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium), color = MaterialTheme.colorScheme.onSurface)
    }
    DividerPremium(modifier = Modifier.padding(vertical = 2.dp))
}

@Composable
private fun InfoChip(label: String, value: String) {
    Column(modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)).padding(horizontal = 10.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
        Text(value, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun AnimatedPulseDot(connected: Boolean, animationsEnabled: Boolean) {
    val infinite = rememberInfiniteTransition(label = "pulse")
    val scale by infinite.animateFloat(initialValue = 1f, targetValue = if (animationsEnabled) 1.35f else 1f, animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "dotScale")
    val alpha by infinite.animateFloat(initialValue = 0.9f, targetValue = if (animationsEnabled) 0.45f else 0.9f, animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "dotAlpha")
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(14.dp)) {
        if (animationsEnabled) Box(modifier = Modifier.size(14.dp * scale).clip(CircleShape).background(StatusSuccess.copy(alpha = alpha * 0.35f)))
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(StatusSuccess))
    }
}

@Composable
private fun CapabilityPreviewCard(deviceModel: IqosDeviceModel) {
    PremiumCard {
        Text("قابلیت‌های مدل", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
        Spacer(Modifier.height(8.dp))
        deviceModel.let { m ->
            val rows = com.example.iqoscontroller.DeviceSnapshot().apply { model = m }.capabilityRows()
            rows.forEach { (k, v) ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(k, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(v, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}
