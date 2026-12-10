package com.example.iqoscontroller.ui.screens

import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.iqoscontroller.SettingsManager
import com.example.iqoscontroller.ui.components.MinimalCard
import com.example.iqoscontroller.ui.theme.*
import com.example.iqoscontroller.viewmodel.AppViewModel

@Composable
fun SettingsScreen(viewModel: AppViewModel, onNavigateToConnection: () -> Unit) {
    val ctx = LocalContext.current
    val settings = viewModel.settings
    val animationsEnabled by settings.animationsEnabledFlow.collectAsState()
    val currentAccent by settings.accentFlow.collectAsState()
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showAboutDeviceDialog by remember { mutableStateOf(false) }

    val createBackupLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) try {
            ctx.contentResolver.openOutputStream(uri)?.use { out -> out.write(viewModel.backup.exportJsonString(true).toByteArray(Charsets.UTF_8)) }
            Toast.makeText(ctx, "پشتیبان ذخیره شد", Toast.LENGTH_LONG).show()
        } catch (e: Exception) { Toast.makeText(ctx, "${e.message}", Toast.LENGTH_LONG).show() }
    }
    val openBackupLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) try {
            val text = ctx.contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) }
            if (text != null) { val res = viewModel.backup.restoreFromJson(text); Toast.makeText(ctx, res.messageFa, Toast.LENGTH_LONG).show(); viewModel.refreshUsage() }
        } catch (e: Exception) { Toast.makeText(ctx, "${e.message}", Toast.LENGTH_LONG).show() }
    }
    val createCsvLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) try {
            val csv = viewModel.backup.exportUsageCsv() + "\n#--- Battery ---\n" + viewModel.backup.exportBatteryCsv()
            ctx.contentResolver.openOutputStream(uri)?.use { out -> out.write(csv.toByteArray(Charsets.UTF_8)) }
            Toast.makeText(ctx, "CSV ذخیره شد", Toast.LENGTH_LONG).show()
        } catch (e: Exception) { Toast.makeText(ctx, "خطا", Toast.LENGTH_LONG).show() }
    }

    fun openSystemSetting(intent: Intent) {
        try { ctx.startActivity(intent) } catch (_: Exception) { Toast.makeText(ctx, "تنظیمات سیستم در دسترس نیست", Toast.LENGTH_SHORT).show() }
    }

    Column(
        modifier = Modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .statusBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = CircleShape, color = Color.White, shadowElevation = 2.dp, border = BorderStroke(1.dp, LightOutline)) {
                Box(modifier = Modifier.size(36.dp), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Search, null, tint = Graphite600, modifier = Modifier.size(18.dp))
                }
            }
            Text("تنظیمات", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, fontSize = 22.sp), color = MaterialTheme.colorScheme.onBackground)
        }

        MinimalCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.size(34.dp).clip(CircleShape).background(Color.White).padding(1.dp).clip(CircleShape).background(LightSurfaceVariant), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Palette, null, tint = Midnight800, modifier = Modifier.size(18.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("ظاهر", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                    Text("تم، رنگ تأکیدی و نمایش برنامه", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("تم", style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp), color = MaterialTheme.colorScheme.onSurface)
                Icon(Icons.Default.Contrast, null, tint = Midnight800.copy(alpha = 0.6f), modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(10.dp))
            var themeMode by remember { mutableStateOf(settings.themeMode) }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                listOf(SettingsManager.ThemeMode.SYSTEM to "سیستم", SettingsManager.ThemeMode.DARK to "تیره", SettingsManager.ThemeMode.LIGHT to "روشن").forEach { (mode, label) ->
                    val sel = themeMode == mode
                    Surface(
                        onClick = { themeMode = mode; settings.themeMode = mode; settings.applyTheme(); Toast.makeText(ctx, "تم به $label تغییر کرد", Toast.LENGTH_SHORT).show() },
                        shape = RoundedCornerShape(20.dp),
                        color = if (sel) Midnight800 else Color.White,
                        border = BorderStroke(1.dp, if (sel) Midnight800 else LightOutline),
                        tonalElevation = 0.dp,
                        shadowElevation = if (sel) 2.dp else 0.dp
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(label, style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp, fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium), color = if (sel) Color.White else MaterialTheme.colorScheme.onSurface)
                            Icon(
                                when (mode) { SettingsManager.ThemeMode.LIGHT -> Icons.Default.WbSunny; SettingsManager.ThemeMode.DARK -> Icons.Default.DarkMode; else -> Icons.Default.PhoneAndroid },
                                null, tint = if (sel) Color.White else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = LightOutlineVariant, thickness = 1.dp)
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("رنگ تأکیدی", style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp), color = MaterialTheme.colorScheme.onSurface)
                Icon(Icons.Default.WaterDrop, null, tint = AccentSage, modifier = Modifier.size(18.dp))
            }
            Text("برای اجزای رابط کاربری مثل دکمه‌ها و سوئیچ‌ها", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                val accents = listOf(
                    SettingsManager.Accent.INDIGO to Color(0xFF6366F1),
                    SettingsManager.Accent.BLUE to Color(0xFF3B82F6),
                    SettingsManager.Accent.TEAL to Color(0xFF06B6D4),
                    SettingsManager.Accent.ELECTRIC to Color(0xFF38BDF8)
                )
                accents.forEach { (acc, col) ->
                    val sel = currentAccent == acc
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(col)
                            .clickable {
                                settings.accent = acc
                                Toast.makeText(ctx, "رنگ تأکیدی: ${acc.labelFa} فعال شد", Toast.LENGTH_SHORT).show()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (sel) Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "انتخاب فعلی: ${currentAccent.labelFa} — بلافاصله روی تم اعمال می‌شود",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = MaterialTheme.colorScheme.primary
            )
        }

        MinimalCard(onClick = onNavigateToConnection) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                    Box(modifier = Modifier.size(34.dp).clip(CircleShape).background(LightSurfaceVariant), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Wifi, null, tint = Midnight800, modifier = Modifier.size(18.dp))
                    }
                    Column {
                        Text("اتصالات", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                        Text("وای‌فای، بلوتوث و اینترنت", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Surface(shape = CircleShape, color = Midnight800) { Icon(Icons.Default.ChevronRight, null, tint = Color.White, modifier = Modifier.size(16.dp).padding(2.dp)) }
            }
        }

        MinimalCard(onClick = { openSystemSetting(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply { putExtra(Settings.EXTRA_APP_PACKAGE, ctx.packageName) }) }) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                    Box(modifier = Modifier.size(34.dp).clip(CircleShape).background(StatusSuccessLight), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Notifications, null, tint = StatusSuccess, modifier = Modifier.size(18.dp))
                    }
                    Column {
                        Text("اعلان‌ها", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                        Text("مدیریت اعلان‌ها و مجوزها", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Icon(Icons.Default.ChevronRight, null, tint = LightOnSurfaceVariant, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = LightOutlineVariant)
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth().clickable { openSystemSetting(Intent(Settings.ACTION_SOUND_SETTINGS)) }) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                    Box(modifier = Modifier.size(28.dp).clip(CircleShape).background(LightSurfaceVariant), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.VolumeUp, null, tint = Graphite600, modifier = Modifier.size(16.dp))
                    }
                    Column {
                        Text("صدا و لرزش", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium, fontSize = 13.sp), color = MaterialTheme.colorScheme.onSurface)
                        Text("میزان صدا و بازخورد لمسی", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Icon(Icons.Default.ChevronRight, null, tint = LightOnSurfaceVariant, modifier = Modifier.size(16.dp))
            }
        }

        MinimalCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.size(34.dp).clip(CircleShape).background(LightSurfaceVariant), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.PhoneIphone, null, tint = Graphite700, modifier = Modifier.size(18.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("نمایش", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                    Text("روشنایی و انیمیشن‌ها", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("انیمیشن‌ها", style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium), color = MaterialTheme.colorScheme.onSurface)
                    Text("افکت‌های حرکت و گذار بین صفحات", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = animationsEnabled, onCheckedChange = { settings.animationsEnabled = it }, colors = SwitchDefaults.colors(checkedTrackColor = Midnight800, checkedThumbColor = Color.White, uncheckedTrackColor = LightOutline, uncheckedThumbColor = Color.White))
            }
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = LightOutlineVariant)
            Spacer(Modifier.height(10.dp))
            var reduceMotion by remember { mutableStateOf(settings.reduceMotion) }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("کاهش حرکت", style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium), color = MaterialTheme.colorScheme.onSurface)
                    Text("برای راحتی چشم، انیمیشن‌ها ملایم‌تر می‌شود", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = reduceMotion, onCheckedChange = { reduceMotion = it; settings.reduceMotion = it; Toast.makeText(ctx, if (it) "کاهش حرکت فعال شد" else "کاهش حرکت غیرفعال شد", Toast.LENGTH_SHORT).show() }, colors = SwitchDefaults.colors(checkedTrackColor = Midnight800, checkedThumbColor = Color.White))
            }
        }

        MinimalCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(modifier = Modifier.size(34.dp).clip(CircleShape).background(Midnight800.copy(alpha = 0.08f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Backup, null, tint = Midnight800, modifier = Modifier.size(18.dp))
                }
                Column {
                    Text("پشتیبان‌گیری", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                    Text("کاملاً آفلاین — داده محلی • JSON و CSV", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = {
                    val name = "IQOS_Backup_${java.text.SimpleDateFormat("yyyy-MM-dd_HH-mm", java.util.Locale.US).format(java.util.Date())}.json"
                    createBackupLauncher.launch(name)
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Midnight800),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
            ) { Icon(Icons.Default.Save, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(8.dp)); Text("ذخیره پشتیبان JSON", fontWeight = FontWeight.Bold) }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = { openBackupLauncher.launch(arrayOf("application/json", "*/*")) },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, LightOutline)
            ) { Icon(Icons.Default.Restore, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(8.dp)); Text("بازیابی از فایل") }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = {
                    val name = "IQOS_History_${java.text.SimpleDateFormat("yyyy-MM-dd_HH-mm", java.util.Locale.US).format(java.util.Date())}.csv"
                    createCsvLauncher.launch(name)
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, LightOutline)
            ) { Icon(Icons.Default.Download, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(8.dp)); Text("خروجی CSV مصرف") }
        }

        MinimalCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(Midnight800), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Bluetooth, null, tint = Color.White, modifier = Modifier.size(18.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("اتصال بلوتوث", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                    Text("جستجو، اتصال و قدرت سیگنال زنده", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Button(onClick = onNavigateToConnection, shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = Midnight800), contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)) {
                    Text("مدیریت", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Default.ChevronRight, null, modifier = Modifier.size(14.dp))
                }
            }
        }

        MinimalCard(onClick = { showPrivacyDialog = true }) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.size(34.dp).clip(CircleShape).background(LightSurfaceVariant), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Shield, null, tint = Graphite600, modifier = Modifier.size(18.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("حریم خصوصی و امنیت", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                    Text("داده‌ها فقط روی دستگاه شما ذخیره می‌شود — بدون ارسال به سرور", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Icon(Icons.Default.ChevronRight, null, tint = LightOnSurfaceVariant, modifier = Modifier.size(18.dp))
            }
        }

        MinimalCard(onClick = { showAboutDeviceDialog = true }) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.size(34.dp).clip(CircleShape).background(LightSurfaceVariant), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Info, null, tint = Graphite600, modifier = Modifier.size(18.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("درباره دستگاه", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                    Text("اطلاعات سخت‌افزار، فریم‌ور و سلامت باتری", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Icon(Icons.Default.ChevronRight, null, tint = LightOnSurfaceVariant, modifier = Modifier.size(18.dp))
            }
        }

        MinimalCard {
            Column {
                Text("درباره برنامه", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(6.dp))
                Text("نسخه 6.3.1 (بیلد 20) — رنگ‌های فعال، داشبورد با انیمیشن ایکاس، Vazirmatn", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                Text("شناسه: com.example.iqoscontroller", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, color = LightOnSurfaceVariant), color = LightOnSurfaceVariant)
                Spacer(Modifier.height(2.dp))
                Text("ذخیره‌سازی: Asia/Tehran • تقویم جلالی • آفلاین", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = LightOnSurfaceVariant)
            }
        }

        OutlinedButton(
            onClick = { viewModel.resetHistory(); Toast.makeText(ctx, "تاریخچه پاک شد", Toast.LENGTH_SHORT).show() },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusError),
            border = BorderStroke(1.dp, StatusError.copy(alpha = 0.32f))
        ) { Icon(Icons.Default.Delete, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(8.dp)); Text("پاک کردن تاریخچه", fontWeight = FontWeight.Bold) }

        Spacer(Modifier.height(12.dp))
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text("حریم خصوصی", fontWeight = FontWeight.Bold) },
            text = { Text("تمام داده‌های مصرف، تنظیمات و تاریخچه فقط روی حافظه محلی دستگاه شما نگهداری می‌شود. هیچ اطلاعاتی بدون اجازه شما به اینترنت ارسال نمی‌شود. پشتیبان‌ها را می‌توانید به‌صورت JSON/CSV ذخیره کنید.", style = MaterialTheme.typography.bodySmall, lineHeight = 18.sp) },
            confirmButton = { TextButton(onClick = { showPrivacyDialog = false }) { Text("متوجه شدم") } },
            shape = RoundedCornerShape(16.dp)
        )
    }
    if (showAboutDeviceDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDeviceDialog = false },
            title = { Text("درباره دستگاه", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("مدل‌ها: IQOS ILUMA / ILUMA Prime / ILUMA One", style = MaterialTheme.typography.bodySmall)
                    Text("اتصال: BLE 5.0 + USB (در صورت پشتیبانی)", style = MaterialTheme.typography.bodySmall)
                    Text("داده‌ها: تعداد پاف، باتری، سیگنال RSSI", style = MaterialTheme.typography.bodySmall)
                    Text("برای جزئیات دقیق، به «کنترل دستگاه» بروید.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            confirmButton = { TextButton(onClick = { showAboutDeviceDialog = false }) { Text("بستن") } },
            shape = RoundedCornerShape(16.dp)
        )
    }
}
