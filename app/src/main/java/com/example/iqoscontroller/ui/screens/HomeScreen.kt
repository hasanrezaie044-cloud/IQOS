package com.example.iqoscontroller.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.iqoscontroller.DeviceState
import com.example.iqoscontroller.jalali.JalaliDate
import com.example.iqoscontroller.ui.components.MinimalCard
import com.example.iqoscontroller.ui.components.MinimalHeroBatteryRing
import com.example.iqoscontroller.ui.theme.*
import com.example.iqoscontroller.viewmodel.AppViewModel

@Composable
fun HomeScreen(viewModel: AppViewModel, onNavigateToSensors: () -> Unit, onNavigateToHistory: () -> Unit, onConnectClick: () -> Unit, onDisconnectClick: () -> Unit) {
    val snapshot by viewModel.snapshot.collectAsState()
    val state by viewModel.connectionState.collectAsState()
    val isConnected by viewModel.isConnected.collectAsState()
    val animationsEnabled by viewModel.settings.animationsEnabledFlow.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .statusBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        AnimatedAppHeader(animationsEnabled = animationsEnabled)

        AnimatedVisibility(visible = true, enter = if (animationsEnabled) fadeIn(tween(MotionTokens.DurationLong)) + slideInVertically(tween(MotionTokens.DurationLong)) else fadeIn()) {
            DashboardHeroCard(
                batteryPercent = snapshot.displayPercent() ?: 71,
                isConnected = isConnected,
                state = state,
                animationsEnabled = animationsEnabled
            )
        }

        Text("میانبرهای سریع", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp), color = MaterialTheme.colorScheme.onSurface)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickActionCard(title = "کنترل دستگاه", subtitle = "تنظیمات حرارت و لرزش", icon = Icons.Default.Tune, containerColor = AccentSageLight, iconTint = AccentSage, modifier = Modifier.weight(1f), onClick = onNavigateToSensors)
            QuickActionCard(title = "آمار مصرف", subtitle = "نمودار و روند هفتگی", icon = Icons.Default.BarChart, containerColor = Color(0xFFE9E2D6).copy(alpha = 0.65f), iconTint = Midnight800, modifier = Modifier.weight(1f), onClick = onNavigateToHistory)
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickActionCard(title = "اتصال", subtitle = if (isConnected) "متصل • ${snapshot.signalQualityFa() ?: "—"}" else "جستجو و اتصال بلوتوث", icon = Icons.Default.Bluetooth, containerColor = Color.White, iconTint = if (isConnected) StatusSuccess else Midnight800, modifier = Modifier.weight(1f), onClick = onConnectClick)
            QuickActionCard(title = "پشتیبان", subtitle = "ذخیره و بازیابی داده", icon = Icons.Default.Backup, containerColor = Color(0xFFF2EEE7), iconTint = Graphite600, modifier = Modifier.weight(1f), onClick = onNavigateToHistory)
        }

        if (!isConnected) {
            Button(
                onClick = onConnectClick,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Midnight800),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp, pressedElevation = 2.dp)
            ) {
                Icon(Icons.Default.BluetoothSearching, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
                Text("جستجو و اتصال دستگاه", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
            }
            Text("بلوتوث و مکان را فعال کنید؛ مجوزها هنگام اتصال درخواست می‌شود.", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        } else {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onDisconnectClick,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusError),
                    border = androidx.compose.foundation.BorderStroke(1.dp, StatusError.copy(alpha = 0.32f))
                ) { Icon(Icons.Default.BluetoothDisabled, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(6.dp)); Text("قطع اتصال") }
                Button(
                    onClick = { viewModel.refreshFullSnapshot() },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Midnight800)
                ) { Icon(Icons.Default.Refresh, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(6.dp)); Text("بروزرسانی زنده") }
            }
        }

        PremiumIdentityCard(
            modelName = snapshot.model.displayName,
            address = snapshot.address,
            isConnected = isConnected,
            state = state
        )

        DashboardFooter()
        if (snapshot.lastUpdatedAt != null) {
            Text(
                "آخرین همگام‌سازی: ${formatLastSync(snapshot.lastUpdatedAt!!)}",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
private fun AnimatedAppHeader(animationsEnabled: Boolean) {
    val infinite = rememberInfiniteTransition(label = "logo")
    val scale by infinite.animateFloat(
        initialValue = 1f, targetValue = 1.03f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "scale"
    )
    val glowAlpha by infinite.animateFloat(
        initialValue = 0.06f, targetValue = 0.14f,
        animationSpec = infiniteRepeatable(tween(2200), RepeatMode.Reverse), label = "glow"
    )
    val rotation by infinite.animateFloat(
        initialValue = -0.6f, targetValue = 0.6f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Reverse), label = "rot"
    )
    val animScale = if (animationsEnabled) scale else 1f
    val animRot = if (animationsEnabled) rotation else 0f
    val animGlow = if (animationsEnabled) glowAlpha else 0.08f

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .graphicsLayer { rotationZ = animRot; scaleX = animScale; scaleY = animScale }
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(Midnight800.copy(alpha = 0.14f + animGlow), Midnight800.copy(alpha = 0.04f), Color.Transparent),
                        radius = 88f
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Midnight800),
                contentAlignment = Alignment.Center
            ) {
                Text("I", color = Color.White, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp))
            }
        }
        Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text("IQOS", style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 4.sp, fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onBackground)
            Text("ILUMA  •  داشبورد", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp, fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Surface(shape = CircleShape, color = Color.White, tonalElevation = 0.dp, shadowElevation = 2.dp, border = androidx.compose.foundation.BorderStroke(1.dp, LightOutline)) {
            Box(modifier = Modifier.size(36.dp), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Person, null, tint = AccentSage, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun DashboardHeroCard(batteryPercent: Int, isConnected: Boolean, state: DeviceState, animationsEnabled: Boolean) {
    val infinite = rememberInfiniteTransition(label = "hero")
    val shimmer by infinite.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3000, easing = LinearEasing), RepeatMode.Restart), label = "shimmer"
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF0F1B33), Color(0xFF0A1430), Color(0xFF121E3B))))
            .padding(18.dp)
    ) {
        if (animationsEnabled) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(120.dp)
                    .background(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.07f * (0.6f + shimmer * 0.4f)), Color.Transparent)), CircleShape)
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(54.dp)
                    .height(96.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.07f))
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Box(modifier = Modifier.width(26.dp).height(3.dp).clip(RoundedCornerShape(2.dp)).background(Color.White.copy(alpha = 0.55f)))
                    Spacer(Modifier.height(10.dp))
                    Box(modifier = Modifier.width(6.dp).height(32.dp).clip(RoundedCornerShape(3.dp)).background(Color.White.copy(alpha = 0.38f)))
                    Spacer(Modifier.height(10.dp))
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(if (isConnected) StatusSuccess else Color.White.copy(alpha = 0.35f)))
                    Spacer(Modifier.height(4.dp))
                    Text("IQOS", style = MaterialTheme.typography.labelSmall.copy(fontSize = 6.sp, letterSpacing = 1.sp), color = Color.White.copy(alpha = 0.42f))
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 8.dp)) {
                MinimalHeroBatteryRing(percent = batteryPercent, modifier = Modifier.size(88.dp))
                Spacer(Modifier.height(6.dp))
                Surface(shape = RoundedCornerShape(20.dp), color = Color.White.copy(alpha = 0.12f)) {
                    Text(
                        if (isConnected) when (state) { DeviceState.READY -> "آماده"; DeviceState.CONNECTED -> "متصل"; else -> "متصل" } else "قطع",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                Text("داشبورد هوشمند", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, letterSpacing = 1.sp), color = Color.White.copy(alpha = 0.68f), textAlign = TextAlign.End)
                Spacer(Modifier.height(2.dp))
                Text("ایکاس شما", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, fontSize = 19.sp), color = Color.White, textAlign = TextAlign.End)
                Text("آماده است", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Light, fontSize = 19.sp), color = Color.White, textAlign = TextAlign.End)
                Spacer(Modifier.height(6.dp))
                Text("مدیریت یکپارچه • آمار زنده • اتصال پایدار", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = Color.White.copy(alpha = 0.62f), textAlign = TextAlign.End)
            }
        }
    }
}

@Composable
private fun QuickActionCard(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, containerColor: Color, iconTint: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, LightOutline.copy(alpha = 0.92f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp, pressedElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(modifier = Modifier.size(38.dp).clip(CircleShape).background(containerColor), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = iconTint, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp), color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, lineHeight = 14.sp), color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                Text("›", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun PremiumIdentityCard(modelName: String, address: String?, isConnected: Boolean, state: DeviceState) {
    MinimalCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier.size(38.dp).clip(CircleShape).background(Midnight800.copy(alpha = 0.08f)).padding(1.dp).clip(CircleShape).background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Box(modifier = Modifier.fillMaxSize().clip(CircleShape).background(Midnight800.copy(alpha = 0.06f)), contentAlignment = Alignment.Center) {
                    Text("IQ", color = Midnight800, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(modelName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(2.dp))
                Text(address?.let { "آدرس: $it" } ?: "آماده اتصال — از میانبر اتصال استفاده کنید", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (isConnected) StatusSuccessLight else LightSurfaceVariant,
                border = androidx.compose.foundation.BorderStroke(1.dp, if (isConnected) StatusSuccess.copy(alpha = 0.28f) else LightOutline)
            ) {
                Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(if (isConnected) StatusSuccess else Graphite400))
                    Text(
                        when (state) { DeviceState.READY -> "آماده"; DeviceState.CONNECTED -> "متصل"; DeviceState.SCANNING -> "جستجو"; DeviceState.CONNECTING -> "اتصال"; else -> "قطع" },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun DashboardFooter() {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(modifier = Modifier.width(44.dp).height(1.dp).background(LightOutlineVariant))
            Text("IQOS ILUMA", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, letterSpacing = 2.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
            Box(modifier = Modifier.width(44.dp).height(1.dp).background(LightOutlineVariant))
        }
        Spacer(Modifier.height(4.dp))
        Text("آینده بهتر، امروز", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun formatLastSync(millis: Long): String {
    val cal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("Asia/Tehran")).apply { timeInMillis = millis }
    val jd = JalaliDate.fromCalendar(cal)
    val time = String.format(java.util.Locale.US, "%02d:%02d", cal.get(java.util.Calendar.HOUR_OF_DAY), cal.get(java.util.Calendar.MINUTE))
    return "${jd.day} ${jd.monthName()}، ساعت $time"
}
