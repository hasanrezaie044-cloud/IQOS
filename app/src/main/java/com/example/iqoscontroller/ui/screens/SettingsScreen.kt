package com.example.iqoscontroller.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.iqoscontroller.SettingsManager
import com.example.iqoscontroller.ui.components.GlassCard
import com.example.iqoscontroller.ui.theme.*
import com.example.iqoscontroller.viewmodel.AppViewModel

@Composable
fun SettingsScreen(viewModel: AppViewModel, onNavigateToConnection: () -> Unit) {
    val ctx = LocalContext.current
    val settings = viewModel.settings
    val animationsEnabled by settings.animationsEnabledFlow.collectAsState()

    val createBackupLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) try {
            ctx.contentResolver.openOutputStream(uri)?.use { out -> out.write(viewModel.backup.exportJsonString(true).toByteArray(Charsets.UTF_8)) }
            Toast.makeText(ctx, "پشتیبان ذخیره شد", Toast.LENGTH_LONG).show()
        } catch (e: Exception) { Toast.makeText(ctx, "خطا: ${e.message}", Toast.LENGTH_LONG).show() }
    }
    val openBackupLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) try {
            val text = ctx.contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) }
            if (text != null) { val res = viewModel.backup.restoreFromJson(text); Toast.makeText(ctx, res.messageFa, Toast.LENGTH_LONG).show(); viewModel.refreshUsage() }
        } catch (e: Exception) { Toast.makeText(ctx, "خطا: ${e.message}", Toast.LENGTH_LONG).show() }
    }
    val createCsvLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) try {
            val csv = viewModel.backup.exportUsageCsv() + "\n#--- Battery ---\n" + viewModel.backup.exportBatteryCsv()
            ctx.contentResolver.openOutputStream(uri)?.use { out -> out.write(csv.toByteArray(Charsets.UTF_8)) }
            Toast.makeText(ctx, "CSV ذخیره شد", Toast.LENGTH_LONG).show()
        } catch (e: Exception) { Toast.makeText(ctx, "خطا", Toast.LENGTH_LONG).show() }
    }

    Column(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF050A1F), Color(0xFF070B1E)))).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Column {
            Text("تنظیمات", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, fontSize = 20.sp), color = Color.White)
            Text("مدیریت دستگاه و داده‌ها", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = Color.White.copy(alpha=0.6f))
        }
        GlassCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(NeonCyan.copy(alpha=0.14f)), contentAlignment = Alignment.Center) { Icon(Icons.Default.Bluetooth, contentDescription = null, tint = NeonCyan) }
                Column(modifier = Modifier.weight(1f)) { Text("اتصال بلوتوث", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White); Text("جستجو و قدرت سیگنال", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = Color.White.copy(alpha=0.6f)) }
                FilledTonalButton(onClick = onNavigateToConnection, shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.filledTonalButtonColors(containerColor = NeonCyan, contentColor = Color.Black)) { Text("مدیریت") }
            }
        }
        GlassCard {
            Text("ظاهر", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
            Text("تم و شخصی‌سازی", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = Color.White.copy(alpha=0.6f))
            Spacer(Modifier.height(12.dp))
            var themeMode by remember { mutableStateOf(settings.themeMode) }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                SettingsManager.ThemeMode.values().forEach { mode ->
                    val selected = themeMode == mode
                    FilterChip(selected = selected, onClick = { themeMode = mode; settings.themeMode = mode; settings.applyTheme() }, label = { Text(mode.labelFa, style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp)) }, shape = RoundedCornerShape(20.dp), colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NeonCyan, selectedLabelColor = Color.Black, containerColor = Color.White.copy(alpha=0.06f), labelColor = Color.White))
                }
            }
            Spacer(Modifier.height(10.dp))
            Text("رنگ تأکیدی", style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp), color = Color.White); Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                SettingsManager.Accent.values().forEach { accent ->
                    val selected = settings.accent == accent
                    FilterChip(selected = selected, onClick = { settings.accent = accent }, label = { Text(accent.labelFa, style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp)) }, shape = RoundedCornerShape(20.dp), colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NeonCyan, selectedLabelColor = Color.Black, containerColor = Color.White.copy(alpha=0.06f), labelColor = Color.White))
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) { Text("حرکت‌های نرم", style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp), color = Color.White); Text("انتقال صفحه", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = Color.White.copy(alpha=0.6f)) }
                Switch(checked = animationsEnabled, onCheckedChange = { settings.animationsEnabled = it }, colors = SwitchDefaults.colors(checkedTrackColor = NeonCyan, checkedThumbColor = Color.White, checkedBorderColor = NeonCyan, uncheckedTrackColor = Color.White.copy(alpha=0.12f)))
            }
        }
        GlassCard {
            Text("پشتیبان‌گیری", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
            Text("کاملاً آفلاین — داده محلی", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = Color.White.copy(alpha=0.6f))
            Spacer(Modifier.height(12.dp))
            Button(onClick = { val name = "IQOS_Backup_${java.text.SimpleDateFormat("yyyy-MM-dd_HH-mm", java.util.Locale.US).format(java.util.Date())}.json"; createBackupLauncher.launch(name) }, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Color.Black)) { Text("ذخیره پشتیبان JSON", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)) }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = { openBackupLauncher.launch(arrayOf("application/json", "*/*")) }, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White), border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha=0.14f))) { Text("بازیابی از فایل") }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = { val name = "IQOS_History_${java.text.SimpleDateFormat("yyyy-MM-dd_HH-mm", java.util.Locale.US).format(java.util.Date())}.csv"; createCsvLauncher.launch(name) }, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White), border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha=0.14f))) { Text("خروجی CSV") }
        }
        GlassCard {
            Text("درباره", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White); Spacer(Modifier.height(6.dp))
            Text("نسخه 6.1.0 (بیلد 17) — Liquid Glass ترند 2026، نئون دارک، کنترل‌های تأییدشده", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = Color.White.copy(alpha=0.6f)); Spacer(Modifier.height(8.dp))
            Text("شناسه: com.example.iqoscontroller", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = Color.White.copy(alpha=0.5f))
        }
        OutlinedButton(onClick = { viewModel.resetHistory(); Toast.makeText(ctx, "تاریخچه پاک شد", Toast.LENGTH_SHORT).show() }, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusError), border = androidx.compose.foundation.BorderStroke(1.dp, StatusError.copy(alpha=0.4f))) { Text("پاک کردن تاریخچه") }
        Spacer(Modifier.height(16.dp))
    }
}
