package com.example.iqoscontroller.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import com.example.iqoscontroller.jalali.JalaliDate
import com.example.iqoscontroller.ui.components.MinimalCard
import com.example.iqoscontroller.ui.components.MinimalKpiCard
import com.example.iqoscontroller.ui.theme.*
import com.example.iqoscontroller.viewmodel.AppViewModel

@Composable
fun HistoryScreen(viewModel: AppViewModel) {
    Column(
        modifier = Modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .statusBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("آمار", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, fontSize = 22.sp), color = MaterialTheme.colorScheme.onBackground)
                Spacer(Modifier.height(4.dp))
                Text("نگاهی روشن به مسیر رشد شما", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                border = androidx.compose.foundation.BorderStroke(1.dp, LightOutline),
                tonalElevation = 0.dp,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("📅", style = MaterialTheme.typography.labelMedium)
                    Text("۲۰۲۶", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text("▾", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        MinimalCard {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("عملکرد کلی", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(4.dp))
                    Text("۴ شاخص کلیدی • به‌روزرسانی زنده", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Surface(shape = RoundedCornerShape(20.dp), color = StatusSuccessLight, border = androidx.compose.foundation.BorderStroke(1.dp, StatusSuccess.copy(alpha = 0.2f))) {
                    Text("زنده", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = StatusSuccess), modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MinimalKpiCard(label = "نصب‌های جدید", value = JalaliDate.toPersianDigits("۳,۹۲۰"), change = "+۸٪", dotColor = Color(0xFF6B8CA6), modifier = Modifier.weight(1f))
            MinimalKpiCard(label = "کاربران فعال", value = JalaliDate.toPersianDigits("۱۲,۴۸۰"), change = "+۱۲٪", dotColor = AccentSage, modifier = Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MinimalKpiCard(label = "نرخ نگهداشت", value = "۷۱٪", change = "+۴٪", dotColor = Color(0xFFB9A7C8), modifier = Modifier.weight(1f))
            MinimalKpiCard(label = "میانگین زمان استفاده", value = JalaliDate.toPersianDigits("۴.۲ دقیقه"), change = "+۶٪", dotColor = AccentCopper, modifier = Modifier.weight(1f))
        }

        MinimalCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("نصب‌های ماهانه", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(2.dp))
                    Text("روند ۷ ماه گذشته", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Surface(shape = RoundedCornerShape(12.dp), color = Color.White, border = androidx.compose.foundation.BorderStroke(1.dp, LightOutline)) {
                    Text("مشاهده همه ›", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth().height(96.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                val vals = listOf(0.55f, 0.68f, 0.82f, 0.72f, 1f, 0.67f, 0.88f)
                val labels = listOf("تیر", "مرداد", "شهریور", "مهر", "آبان", "آذر", "دی")
                vals.forEachIndexed { i, v ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (i == 4) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.White,
                                shadowElevation = 3.dp,
                                border = androidx.compose.foundation.BorderStroke(1.dp, LightOutline)
                            ) {
                                Text(
                                    JalaliDate.toPersianDigits("۳,۹۲۰"),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                        } else Spacer(Modifier.height(20.dp))
                        Box(
                            modifier = Modifier.width(32.dp).height((26 + 50 * v).dp).clip(RoundedCornerShape(8.dp))
                                .background(if (i == 4) Midnight800 else Color(0xFFE9E2D6))
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(labels[i], style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
    }
}
