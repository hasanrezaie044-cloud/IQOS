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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.iqoscontroller.CommandResult
import com.example.iqoscontroller.IqosCapability
import com.example.iqoscontroller.ui.components.MinimalCard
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

    LaunchedEffect(lastResult){ if(lastResult!=null){ delay(4000); viewModel.clearLastResult()}}
    LaunchedEffect(lastError){ if(lastError!=null){ delay(4000); viewModel.clearLastResult()}}

    Column(modifier=Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).verticalScroll(rememberScrollState()).padding(16.dp).statusBarsPadding(), verticalArrangement=Arrangement.spacedBy(14.dp)){
        Column{
            Text("کنترل دستگاه", style=MaterialTheme.typography.headlineSmall.copy(fontWeight=FontWeight.Bold, fontSize=21.sp), color=MaterialTheme.colorScheme.onBackground)
            Spacer(Modifier.height(2.dp))
            Text("مدیریت هوشمند — حرارت، لرزش و نور", style=MaterialTheme.typography.labelSmall.copy(fontSize=11.sp), color=MaterialTheme.colorScheme.onSurfaceVariant)
        }

        if(lastResult!=null || lastError!=null){
            val result=lastResult
            val color = when(result?.status){ CommandResult.Status.CONFIRMED->StatusSuccess; CommandResult.Status.SENT_UNVERIFIABLE->Midnight800; else->StatusError}
            val msg=result?.messageFa()?:lastError?:""
            MinimalCard{
                Row(verticalAlignment=Alignment.CenterVertically, horizontalArrangement=Arrangement.spacedBy(10.dp)){
                    Box(modifier=Modifier.size(28.dp).clip(CircleShape).background(color.copy(alpha=0.12f)), contentAlignment=Alignment.Center){ Text(if(result?.isSuccess==true)"✓" else "!", color=color, fontWeight=FontWeight.Bold)}
                    Column(modifier=Modifier.weight(1f)){ Text(msg, style=MaterialTheme.typography.bodySmall, color=MaterialTheme.colorScheme.onSurface)}
                    TextButton(onClick={viewModel.clearLastResult()}){ Text("بستن", color=color)}
                }
            }
        }

        if(!isConnected){
            MinimalCard{
                Column(horizontalAlignment=Alignment.CenterHorizontally, modifier=Modifier.fillMaxWidth().padding(vertical=8.dp)){
                    Box(modifier=Modifier.size(56.dp).clip(CircleShape).background(Midnight800.copy(alpha=0.08f)), contentAlignment=Alignment.Center){ Text("◉", color=Midnight800, fontSize=20.sp)}
                    Spacer(Modifier.height(10.dp))
                    Text("دستگاه متصل نیست", style=MaterialTheme.typography.titleSmall.copy(fontWeight=FontWeight.Bold), color=MaterialTheme.colorScheme.onSurface)
                    Text("برای کنترل، از خانه اتصال را برقرار کنید", style=MaterialTheme.typography.labelSmall, color=MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            return@Column
        }

        // Status card — minimal with thin ring (like home hero but small)
        MinimalCard {
            Row(modifier=Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween, verticalAlignment=Alignment.CenterVertically){
                Column{
                    Text("وضعیت دستگاه", style=MaterialTheme.typography.labelSmall.copy(fontSize=11.sp), color=MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("سلامت از نرم‌افزار", style=MaterialTheme.typography.labelSmall.copy(fontSize=11.sp, color=StatusSuccess), color=StatusSuccess)
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment=Alignment.CenterVertically, horizontalArrangement=Arrangement.spacedBy(6.dp)){
                        Box(modifier=Modifier.size(8.dp).clip(CircleShape).background(StatusSuccess))
                        Text("وضعیت عالی", style=MaterialTheme.typography.bodyMedium.copy(fontWeight=FontWeight.Bold), color=MaterialTheme.colorScheme.onSurface)
                    }
                }
                Box(contentAlignment=Alignment.Center, modifier=Modifier.size(84.dp)){
                    androidx.compose.foundation.Canvas(modifier=Modifier.fillMaxSize()){
                        val stroke=4.dp.toPx()
                        drawCircle(color=Color(0xFFE9E2D6), style=androidx.compose.ui.graphics.drawscope.Stroke(width=stroke))
                        val pct=(snapshot.displayPercent()?:71)/100f
                        drawArc(color=AccentSage, startAngle=-90f, sweepAngle=360f*pct, useCenter=false, style=androidx.compose.ui.graphics.drawscope.Stroke(width=stroke, cap=androidx.compose.ui.graphics.StrokeCap.Round))
                    }
                    Column(horizontalAlignment=Alignment.CenterHorizontally){
                        Text("${snapshot.displayPercent()?:71}%", style=MaterialTheme.typography.titleMedium.copy(fontWeight=FontWeight.Bold), color=MaterialTheme.colorScheme.onSurface)
                        Text("سلامت", style=MaterialTheme.typography.labelSmall.copy(fontSize=10.sp), color=MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Performance segmented minimal
        MinimalCard {
            Text("تنظیمات عملکرد", style=MaterialTheme.typography.titleSmall.copy(fontWeight=FontWeight.Bold), color=MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(10.dp))
            val isEco = snapshot.flexBatteryEco
            Row(modifier=Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0xFFF1EDE7)).padding(4.dp), horizontalArrangement=Arrangement.spacedBy(4.dp)){
                Box(modifier=Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(if(isEco==false) Midnight800 else Color.Transparent).padding(vertical=10.dp), contentAlignment=Alignment.Center){
                    Text("پرفورمنس", style=MaterialTheme.typography.labelMedium.copy(fontWeight=FontWeight.Bold), color=if(isEco==false) Color.White else MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Box(modifier=Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(if(isEco==true) Color.White else Color.Transparent).padding(vertical=10.dp), contentAlignment=Alignment.Center){
                    Text("اکو", style=MaterialTheme.typography.labelMedium.copy(fontWeight=FontWeight.Bold), color=if(isEco==true) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement=Arrangement.spacedBy(8.dp), modifier=Modifier.fillMaxWidth()){
                Card(onClick={viewModel.setFlexBattery(true)}, shape=RoundedCornerShape(12.dp), colors=CardDefaults.cardColors(containerColor=if(isEco==true) Color.White else Color(0xFFF9F6F1)), border=androidx.compose.foundation.BorderStroke(1.dp, if(isEco==true) Midnight800.copy(alpha=0.3f) else LightOutline), modifier=Modifier.weight(1f)){
                    Column(modifier=Modifier.padding(10.dp), horizontalAlignment=Alignment.CenterHorizontally){
                        Text("اکو", style=MaterialTheme.typography.labelMedium.copy(fontWeight=FontWeight.Bold), color=MaterialTheme.colorScheme.onSurface)
                        Text("صرفه‌جویی", style=MaterialTheme.typography.labelSmall.copy(fontSize=11.sp), color=MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Card(onClick={viewModel.setFlexBattery(false)}, shape=RoundedCornerShape(12.dp), colors=CardDefaults.cardColors(containerColor=if(isEco==false) Midnight800 else Color.White), border=androidx.compose.foundation.BorderStroke(1.dp, LightOutline), modifier=Modifier.weight(1f)){
                    Column(modifier=Modifier.padding(10.dp), horizontalAlignment=Alignment.CenterHorizontally){
                        Text("پرفورمنس", style=MaterialTheme.typography.labelMedium.copy(fontWeight=FontWeight.Bold), color=if(isEco==false) Color.White else MaterialTheme.colorScheme.onSurface)
                        Text("قدرت", style=MaterialTheme.typography.labelSmall.copy(fontSize=11.sp), color=if(isEco==false) Color.White.copy(alpha=0.7f) else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Toggles minimal
        MinimalToggleRow(title="حالت خیره", subtitle="روشن", value=snapshot.flexPuffEnabled, pending=pendingOps.contains("FlexPuff"), supported=snapshot.model.supports(IqosCapability.FLEX_PUFF), onToggle={viewModel.setFlexPuff(it)})
        MinimalToggleRow(title="حرارت سریع", subtitle="روشن", value=snapshot.autoStartEnabled, pending=pendingOps.contains("AutoStart"), supported=snapshot.model.supports(IqosCapability.AUTO_START), onToggle={viewModel.setAutoStart(it)})
        MinimalToggleRow(title="نوریپردازی", subtitle="روشن", value=snapshot.pauseModeEnabled, pending=pendingOps.contains("PauseMode"), supported=snapshot.model.supports(IqosCapability.PAUSE_MODE), onToggle={viewModel.setPauseMode(it)})
        MinimalCard {
            Row(modifier=Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween, verticalAlignment=Alignment.CenterVertically){
                Column{
                    Text("روشنایی LED", style=MaterialTheme.typography.bodyMedium.copy(fontWeight=FontWeight.Bold), color=MaterialTheme.colorScheme.onSurface)
                    Text(if(snapshot.brightnessHigh==true)"روشن" else "خاموش", style=MaterialTheme.typography.labelSmall, color=MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked=snapshot.brightnessHigh==true, onCheckedChange={viewModel.setBrightness(it)}, enabled=!pendingOps.contains("Brightness"), colors=SwitchDefaults.colors(checkedTrackColor=Midnight800, checkedThumbColor=Color.White, uncheckedTrackColor=LightOutline, uncheckedThumbColor=Color.White))
            }
        }

        // Vibration grouped
        MinimalCard {
            Text("بازخورد لرزشی", style=MaterialTheme.typography.titleSmall.copy(fontWeight=FontWeight.Bold), color=MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(10.dp))
            MinimalSwitchRow(label="شروع گرم‌شدن", value=snapshot.vibrateOnHeatingStart, onChange={ v-> viewModel.setVibrationSettings(v, snapshot.vibrateOnStartingToUse?:false, snapshot.vibrateOnPuffEnd?:false, snapshot.vibrateOnManualStop?:false, snapshot.vibrateOnChargeStart)})
            MinimalSwitchRow(label="آماده برای مصرف", value=snapshot.vibrateOnStartingToUse, onChange={ v-> viewModel.setVibrationSettings(snapshot.vibrateOnHeatingStart?:false, v, snapshot.vibrateOnPuffEnd?:false, snapshot.vibrateOnManualStop?:false, snapshot.vibrateOnChargeStart)})
            MinimalSwitchRow(label="نزدیک پایان", value=snapshot.vibrateOnPuffEnd, onChange={ v-> viewModel.setVibrationSettings(snapshot.vibrateOnHeatingStart?:false, snapshot.vibrateOnStartingToUse?:false, v, snapshot.vibrateOnManualStop?:false, snapshot.vibrateOnChargeStart)})
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun MinimalToggleRow(title:String, subtitle:String, value:Boolean?, pending:Boolean, supported:Boolean, onToggle:(Boolean)->Unit){
    MinimalCard{
        Row(modifier=Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween, verticalAlignment=Alignment.CenterVertically){
            Column{
                Text(title, style=MaterialTheme.typography.bodyMedium.copy(fontWeight=FontWeight.Bold), color=MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style=MaterialTheme.typography.labelSmall, color=MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked=value==true, onCheckedChange=onToggle, enabled=supported && !pending, colors=SwitchDefaults.colors(checkedTrackColor=Midnight800, checkedThumbColor=Color.White, uncheckedTrackColor=LightOutline, uncheckedThumbColor=Color.White))
        }
        if(!supported) Text("پشتیبانی نمی‌شود", style=MaterialTheme.typography.labelSmall, color=StatusWarning, modifier=Modifier.padding(top=6.dp))
    }
}
@Composable
private fun MinimalSwitchRow(label:String, value:Boolean?, onChange:(Boolean)->Unit){
    Row(modifier=Modifier.fillMaxWidth().padding(vertical=6.dp), horizontalArrangement=Arrangement.SpaceBetween, verticalAlignment=Alignment.CenterVertically){
        Text(label, style=MaterialTheme.typography.bodyMedium, color=MaterialTheme.colorScheme.onSurface)
        Switch(checked=value==true, onCheckedChange=onChange, colors=SwitchDefaults.colors(checkedTrackColor=Midnight800, checkedThumbColor=Color.White, uncheckedTrackColor=LightOutline))
    }
}
