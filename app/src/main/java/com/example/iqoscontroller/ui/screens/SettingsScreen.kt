package com.example.iqoscontroller.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.iqoscontroller.ui.components.DividerPremium
import com.example.iqoscontroller.ui.components.PremiumCard
import com.example.iqoscontroller.ui.components.SectionHeader
import com.example.iqoscontroller.ui.theme.*
import com.example.iqoscontroller.viewmodel.AppViewModel

@Composable
fun SettingsScreen(
    viewModel: AppViewModel,
    onNavigateToConnection: () -> Unit
) {
    val ctx = LocalContext.current
    val settings = viewModel.settings
    val animationsEnabled by settings.animationsEnabledFlow.collectAsState()
    // SettingsManager has no direct notificationsEnabled? check actual API
    // Use prefs directly for background sync

    val createBackupLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            try {
                ctx.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(viewModel.backup.exportJsonString(true).toByteArray(Charsets.UTF_8))
                }
                Toast.makeText(ctx, "پشتیبان ذخیره شد", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(ctx, "خطا: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
    val openBackupLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                val text = ctx.contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) }
                if (text != null) {
                    val res = viewModel.backup.restoreFromJson(text)
                    Toast.makeText(ctx, res.messageFa, Toast.LENGTH_LONG).show()
                    viewModel.refreshUsage()
                }
            } catch (e: Exception) {
                Toast.makeText(ctx, "خطا: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
    val createCsvLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) {
            try {
                val csv = viewModel.backup.exportUsageCsv() + "\n#--- Battery ---\n" + viewModel.backup.exportBatteryCsv()
                ctx.contentResolver.openOutputStream(uri)?.use { out -> out.write(csv.toByteArray(Charsets.UTF_8)) }
                Toast.makeText(ctx, "CSV ذخیره شد", Toast.LENGTH_LONG).show()
            } catch (e: Exception) { Toast.makeText(ctx, "خطا", Toast.LENGTH_LONG).show() }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("تنظیمات", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Light), color = MaterialTheme.colorScheme.onBackground)
        Text("مدیریت دستگاه و داده‌ها", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

        // Connection card — redesigned, not technical
        PremiumCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(shape = RoundedCornerShape(12.dp), color = Indigo50) {
                    Box(modifier = Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Bluetooth, contentDescription = null, tint = Indigo800)
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("اتصال بلوتوث", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface)
                    Text("جستجو، اتصال، قدرت سیگنال و مجوزها", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                FilledTonalButton(onClick = onNavigateToConnection, shape = RoundedCornerShape(12.dp)) {
                    Text("مدیریت")
                }
            }
        }

        // Appearance
        PremiumCard {
            SectionHeader(title = "ظاهر", subtitle = "تم و شخصی‌سازی")
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("حالت تیره", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text("تم پریمیوم تیره/روشن", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                var dark by remember { mutableStateOf(settings.themeMode.name == "DARK") }
                Switch(checked = dark, onCheckedChange = {
                    dark = it
                    settings.themeMode = if (it) com.example.iqoscontroller.SettingsManager.ThemeMode.DARK else com.example.iqoscontroller.SettingsManager.ThemeMode.LIGHT
                    settings.applyTheme()
                    Toast.makeText(ctx, "تم تغییر کرد", Toast.LENGTH_SHORT).show()
                })
            }
            Spacer(Modifier.height(12.dp))
            DividerPremium()
            Spacer(Modifier.height(12.dp))
            Text("رنگ تأکیدی", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                com.example.iqoscontroller.SettingsManager.Accent.values().forEach { accent ->
                    val selected = settings.accent == accent
                    FilterChip(
                        selected = selected,
                        onClick = {
                            settings.accent = accent
                            Toast.makeText(ctx, "تأکید: ${accent.labelFa}", Toast.LENGTH_SHORT).show()
                        },
                        label = { Text(accent.labelFa, style = MaterialTheme.typography.labelSmall) },
                        shape = RoundedCornerShape(20.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Indigo800,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        // Backup
        PremiumCard {
            SectionHeader(title = "پشتیبان‌گیری", subtitle = "کاملاً آفلاین — داده محلی")
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = {
                    val name = "IQOS_Backup_${java.text.SimpleDateFormat("yyyy-MM-dd_HH-mm", java.util.Locale.US).format(java.util.Date())}.json"
                    createBackupLauncher.launch(name)
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Indigo800)
            ) { Text("ذخیره پشتیبان JSON") }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = { openBackupLauncher.launch(arrayOf("application/json", "*/*")) },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) { Text("بازیابی از فایل") }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = {
                    val name = "IQOS_History_${java.text.SimpleDateFormat("yyyy-MM-dd_HH-mm", java.util.Locale.US).format(java.util.Date())}.csv"
                    createCsvLauncher.launch(name)
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) { Text("خروجی CSV") }
        }

        // Dashboard toggles
        PremiumCard {
            SectionHeader(title = "داشبورد")
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("نمایش باتری در داشبورد", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                var show by remember { mutableStateOf(settings.dashboardShowBattery) }
                Switch(checked = show, onCheckedChange = { show = it; settings.dashboardShowBattery = it })
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("حرکت‌های نرم", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text("انتقال صفحه و نمایش زنده", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(
                    checked = animationsEnabled,
                    onCheckedChange = { settings.animationsEnabled = it }
                )
            }
        }

        // About
        PremiumCard {
            Text("درباره", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(8.dp))
            Text("نسخه 5.3.0 (بیلد 14) — رابط پریمیوم روان، حرکت‌های قابل‌کنترل و نمایش ساده‌تر وضعیت دستگاه", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp))
            Text("شناسه برنامه: com.example.iqoscontroller", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("کافه‌بازار آماده • بدون حساب آنلاین • حریم خصوصی محترم", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        // Reset
        OutlinedButton(
            onClick = {
                viewModel.resetHistory()
                Toast.makeText(ctx, "تاریخچه پاک شد", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusError)
        ) { Text("پاک کردن تاریخچه") }

        Spacer(Modifier.height(8.dp))
    }
}
