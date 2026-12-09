package com.example.iqoscontroller.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Search row + title (mockup)
        Row(modifier=Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween, verticalAlignment=Alignment.CenterVertically){
            Icon(Icons.Default.Search, null, tint=MaterialTheme.colorScheme.onSurfaceVariant, modifier=Modifier.size(22.dp))
            Text("تنظیمات", style=MaterialTheme.typography.headlineSmall.copy(fontWeight=FontWeight.Bold, fontSize=22.sp), color=MaterialTheme.colorScheme.onBackground)
        }

        // ظاهر — تم و رنگ تأکیدی
        MinimalCard {
            Row(verticalAlignment=Alignment.CenterVertically, horizontalArrangement=Arrangement.spacedBy(10.dp), modifier=Modifier.fillMaxWidth()){
                Box(modifier=Modifier.size(32.dp).clip(CircleShape).background(Color.White), contentAlignment=Alignment.Center){ Icon(Icons.Default.Palette, null, tint=Graphite600, modifier=Modifier.size(18.dp)) }
                Column(modifier=Modifier.weight(1f)){
                    Text("ظاهر", style=MaterialTheme.typography.titleSmall.copy(fontWeight=FontWeight.Bold), color=MaterialTheme.colorScheme.onSurface)
                    Text("تم، رنگ تأکیدی و نمایش برنامه", style=MaterialTheme.typography.labelSmall.copy(fontSize=11.sp), color=MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment=Alignment.CenterVertically, horizontalArrangement=Arrangement.SpaceBetween, modifier=Modifier.fillMaxWidth()){
                Text("تم", style=MaterialTheme.typography.titleSmall.copy(fontSize=13.sp), color=MaterialTheme.colorScheme.onSurface)
                Icon(Icons.Default.Contrast, null, tint=MaterialTheme.colorScheme.onSurfaceVariant, modifier=Modifier.size(18.dp))
            }
            Spacer(Modifier.height(8.dp))
            var themeMode by remember{ mutableStateOf(settings.themeMode)}
            Row(horizontalArrangement=Arrangement.spacedBy(8.dp), modifier=Modifier.fillMaxWidth()){
                listOf(SettingsManager.ThemeMode.SYSTEM to "سیستم", SettingsManager.ThemeMode.DARK to "تیره", SettingsManager.ThemeMode.LIGHT to "روشن").forEach{ (mode,label) ->
                    val sel = themeMode==mode
                    Surface(onClick={ themeMode=mode; settings.themeMode=mode; settings.applyTheme()}, shape=RoundedCornerShape(20.dp), color=if(sel) Midnight800 else Color.White, border=BorderStroke(1.dp, if(sel) Midnight800 else LightOutline), tonalElevation=0.dp){
                        Row(modifier=Modifier.padding(horizontal=14.dp, vertical=8.dp), verticalAlignment=Alignment.CenterVertically, horizontalArrangement=Arrangement.spacedBy(6.dp)){
                            Text(label, style=MaterialTheme.typography.labelMedium.copy(fontSize=12.sp, fontWeight=if(sel) FontWeight.Bold else FontWeight.Normal), color=if(sel) Color.White else MaterialTheme.colorScheme.onSurface)
                            Icon(when(mode){SettingsManager.ThemeMode.LIGHT->Icons.Default.WbSunny; SettingsManager.ThemeMode.DARK->Icons.Default.DarkMode; else->Icons.Default.PhoneAndroid}, null, tint=if(sel) Color.White else MaterialTheme.colorScheme.onSurfaceVariant, modifier=Modifier.size(14.dp))
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color=LightOutlineVariant, thickness=1.dp)
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment=Alignment.CenterVertically, horizontalArrangement=Arrangement.SpaceBetween, modifier=Modifier.fillMaxWidth()){
                Text("رنگ تأکیدی", style=MaterialTheme.typography.titleSmall.copy(fontSize=13.sp), color=MaterialTheme.colorScheme.onSurface)
                Icon(Icons.Default.WaterDrop, null, tint=MaterialTheme.colorScheme.onSurfaceVariant, modifier=Modifier.size(18.dp))
            }
            Text("برای اجزای رابط کاربری مثل دکمه‌ها و سوئیچ‌ها", style=MaterialTheme.typography.labelSmall.copy(fontSize=11.sp), color=MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){
                val accents = listOf(Color(0xFFD8AFAF) to "صورتی", Color(0xFFD8BFA6) to "بژ", Color(0xFF4A6B8A) to "نیلی", Color(0xFF7BA6B5) to "آبی", Color(0xFF9AA8C0) to "بنفش", Color(0xFFA8C0A8) to "سبز")
                accents.forEach{ (c,_) ->
                    val sel = settings.accent.name.contains("INDIGO") && c==Color(0xFF4A6B8A) // simplified
                    Box(modifier=Modifier.size(36.dp).clip(CircleShape).background(c).then(if(sel) Modifier.background(Color.White.copy(alpha=0.0f)) else Modifier), contentAlignment=Alignment.Center){
                        if(sel) Icon(Icons.Default.Check, null, tint=Color.White, modifier=Modifier.size(16.dp))
                    }
                }
            }
        }

        // اتصالات
        MinimalCard {
            Row(verticalAlignment=Alignment.CenterVertically, horizontalArrangement=Arrangement.SpaceBetween, modifier=Modifier.fillMaxWidth()){
                Column(modifier=Modifier.weight(1f)){
                    Text("اتصالات", style=MaterialTheme.typography.titleSmall.copy(fontWeight=FontWeight.Bold), color=MaterialTheme.colorScheme.onSurface)
                    Text("وای‌فای، بلوتوث و اینترنت", style=MaterialTheme.typography.labelSmall.copy(fontSize=11.sp), color=MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Icon(Icons.Default.Wifi, null, tint=MaterialTheme.colorScheme.onSurfaceVariant, modifier=Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("‹", color=MaterialTheme.colorScheme.onSurfaceVariant, fontSize=18.sp)
            }
        }

        // اعلان‌ها
        MinimalCard {
            Row(verticalAlignment=Alignment.CenterVertically, horizontalArrangement=Arrangement.SpaceBetween, modifier=Modifier.fillMaxWidth()){
                Column(modifier=Modifier.weight(1f)){
                    Text("اعلان‌ها", style=MaterialTheme.typography.titleSmall.copy(fontWeight=FontWeight.Bold), color=MaterialTheme.colorScheme.onSurface)
                    Text("مدیریت اعلان‌ها و مجوزها", style=MaterialTheme.typography.labelSmall.copy(fontSize=11.sp), color=MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Icon(Icons.Default.Notifications, null, tint=MaterialTheme.colorScheme.onSurfaceVariant, modifier=Modifier.size(20.dp))
                Text("‹", color=MaterialTheme.colorScheme.onSurfaceVariant, fontSize=18.sp)
            }
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color=LightOutlineVariant)
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment=Alignment.CenterVertically, horizontalArrangement=Arrangement.SpaceBetween, modifier=Modifier.fillMaxWidth()){
                Column{
                    Text("صدا و لرزش", style=MaterialTheme.typography.titleSmall.copy(fontWeight=FontWeight.Bold), color=MaterialTheme.colorScheme.onSurface)
                    Text("میزان صدا، زنگ تماس و بازخورد لمسی", style=MaterialTheme.typography.labelSmall.copy(fontSize=11.sp), color=MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Icon(Icons.Default.VolumeUp, null, tint=MaterialTheme.colorScheme.onSurfaceVariant, modifier=Modifier.size(20.dp))
                Text("‹", color=MaterialTheme.colorScheme.onSurfaceVariant, fontSize=18.sp)
            }
        }

        // نمایش
        MinimalCard {
            Row(verticalAlignment=Alignment.CenterVertically, horizontalArrangement=Arrangement.spacedBy(10.dp), modifier=Modifier.fillMaxWidth()){
                Icon(Icons.Default.PhoneIphone, null, tint=MaterialTheme.colorScheme.onSurfaceVariant, modifier=Modifier.size(20.dp))
                Column(modifier=Modifier.weight(1f)){
                    Text("نمایش", style=MaterialTheme.typography.titleSmall.copy(fontWeight=FontWeight.Bold), color=MaterialTheme.colorScheme.onSurface)
                    Text("روشنایی، مدت‌زمان خاموشی صفحه و اندازه متن", style=MaterialTheme.typography.labelSmall.copy(fontSize=11.sp), color=MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(modifier=Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween, verticalAlignment=Alignment.CenterVertically){
                Column(modifier=Modifier.weight(1f)){
                    Text("روشنایی خودکار", style=MaterialTheme.typography.bodyMedium.copy(fontSize=13.sp), color=MaterialTheme.colorScheme.onSurface)
                    Text("تنظیم خودکار روشنایی بر اساس نور محیط", style=MaterialTheme.typography.labelSmall.copy(fontSize=11.sp), color=MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked=animationsEnabled, onCheckedChange={settings.animationsEnabled=it}, colors=SwitchDefaults.colors(checkedTrackColor=Midnight800, checkedThumbColor=Color.White))
                Icon(Icons.Default.WbSunny, null, tint=MaterialTheme.colorScheme.onSurfaceVariant, modifier=Modifier.size(18.dp))
            }
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color=LightOutlineVariant)
            Spacer(Modifier.height(10.dp))
            Row(modifier=Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween, verticalAlignment=Alignment.CenterVertically){
                Column(modifier=Modifier.weight(1f)){
                    Text("حالت مطالعه", style=MaterialTheme.typography.bodyMedium.copy(fontSize=13.sp), color=MaterialTheme.colorScheme.onSurface)
                    Text("کاهش نور آبی برای راحتی چشم", style=MaterialTheme.typography.labelSmall.copy(fontSize=11.sp), color=MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked=false, onCheckedChange={}, colors=SwitchDefaults.colors(uncheckedThumbColor=Color.White, uncheckedTrackColor=LightOutline))
                Icon(Icons.Default.MenuBook, null, tint=MaterialTheme.colorScheme.onSurfaceVariant, modifier=Modifier.size(18.dp))
            }
        }

        // پشتیبان‌گیری (preserve functionality) — minimal style
        MinimalCard {
            Text("پشتیبان‌گیری", style=MaterialTheme.typography.titleSmall.copy(fontWeight=FontWeight.Bold), color=MaterialTheme.colorScheme.onSurface)
            Text("کاملاً آفلاین — داده محلی", style=MaterialTheme.typography.labelSmall.copy(fontSize=11.sp), color=MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp))
            Button(onClick={ val name="IQOS_Backup_${java.text.SimpleDateFormat("yyyy-MM-dd_HH-mm", java.util.Locale.US).format(java.util.Date())}.json"; createBackupLauncher.launch(name)}, modifier=Modifier.fillMaxWidth().height(48.dp), shape=RoundedCornerShape(14.dp), colors=ButtonDefaults.buttonColors(containerColor=Midnight800)){ Text("ذخیره پشتیبان JSON") }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick={ openBackupLauncher.launch(arrayOf("application/json","*/*"))}, modifier=Modifier.fillMaxWidth().height(48.dp), shape=RoundedCornerShape(14.dp)){ Text("بازیابی از فایل") }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick={ val name="IQOS_History_${java.text.SimpleDateFormat("yyyy-MM-dd_HH-mm", java.util.Locale.US).format(java.util.Date())}.csv"; createCsvLauncher.launch(name)}, modifier=Modifier.fillMaxWidth().height(48.dp), shape=RoundedCornerShape(14.dp)){ Text("خروجی CSV") }
        }

        // بلوتوث card (preserve)
        MinimalCard {
            Row(verticalAlignment=Alignment.CenterVertically, horizontalArrangement=Arrangement.spacedBy(10.dp)){
                Box(modifier=Modifier.size(32.dp).clip(CircleShape).background(Midnight800.copy(alpha=0.08f)), contentAlignment=Alignment.Center){ Icon(Icons.Default.Bluetooth, null, tint=Midnight800, modifier=Modifier.size(18.dp))}
                Column(modifier=Modifier.weight(1f)){
                    Text("اتصال بلوتوث", style=MaterialTheme.typography.titleSmall.copy(fontWeight=FontWeight.Bold), color=MaterialTheme.colorScheme.onSurface)
                    Text("جستجو و قدرت سیگنال", style=MaterialTheme.typography.labelSmall.copy(fontSize=11.sp), color=MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Button(onClick=onNavigateToConnection, shape=RoundedCornerShape(14.dp), colors=ButtonDefaults.buttonColors(containerColor=Midnight800)){ Text("مدیریت") }
            }
        }

        // درباره
        MinimalCard {
            Row(verticalAlignment=Alignment.CenterVertically, horizontalArrangement=Arrangement.spacedBy(10.dp), modifier=Modifier.fillMaxWidth()){
                Icon(Icons.Default.Shield, null, tint=MaterialTheme.colorScheme.onSurfaceVariant, modifier=Modifier.size(20.dp))
                Column(modifier=Modifier.weight(1f)){
                    Text("حریم خصوصی و امنیت", style=MaterialTheme.typography.titleSmall.copy(fontWeight=FontWeight.Bold), color=MaterialTheme.colorScheme.onSurface)
                    Text("قفل صفحه، گذرواژه و مجوزهای برنامه", style=MaterialTheme.typography.labelSmall.copy(fontSize=11.sp), color=MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text("‹", color=MaterialTheme.colorScheme.onSurfaceVariant, fontSize=18.sp)
            }
        }
        MinimalCard {
            Row(verticalAlignment=Alignment.CenterVertically, horizontalArrangement=Arrangement.spacedBy(10.dp), modifier=Modifier.fillMaxWidth()){
                Icon(Icons.Default.Info, null, tint=MaterialTheme.colorScheme.onSurfaceVariant, modifier=Modifier.size(20.dp))
                Column(modifier=Modifier.weight(1f)){
                    Text("درباره تلفن", style=MaterialTheme.typography.titleSmall.copy(fontWeight=FontWeight.Bold), color=MaterialTheme.colorScheme.onSurface)
                    Text("اطلاعات دستگاه و نسخه اندروید", style=MaterialTheme.typography.labelSmall.copy(fontSize=11.sp), color=MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text("‹", color=MaterialTheme.colorScheme.onSurfaceVariant, fontSize=18.sp)
            }
        }
        MinimalCard {
            Text("درباره", style=MaterialTheme.typography.titleSmall.copy(fontWeight=FontWeight.Bold), color=MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(6.dp))
            Text("نسخه 6.2.0 (بیلد 18) — مینیمال پریمیوم 2026، Vazirmatn، کنترل‌های تأییدشده", style=MaterialTheme.typography.labelSmall.copy(fontSize=11.sp), color=MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            Text("شناسه: com.example.iqoscontroller", style=MaterialTheme.typography.labelSmall.copy(fontSize=10.sp), color=MaterialTheme.colorScheme.onSurfaceVariant)
        }
        OutlinedButton(onClick={ viewModel.resetHistory(); Toast.makeText(ctx,"تاریخچه پاک شد", Toast.LENGTH_SHORT).show()}, modifier=Modifier.fillMaxWidth().height(48.dp), shape=RoundedCornerShape(14.dp), colors=ButtonDefaults.outlinedButtonColors(contentColor=StatusError), border=BorderStroke(1.dp, StatusError.copy(alpha=0.3f))){ Text("پاک کردن تاریخچه") }
        Spacer(Modifier.height(16.dp))
    }
}
