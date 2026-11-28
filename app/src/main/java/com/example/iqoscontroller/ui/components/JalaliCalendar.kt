package com.example.iqoscontroller.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.iqoscontroller.jalali.JalaliDate
import com.example.iqoscontroller.ui.theme.*

@Composable
fun JalaliCalendarView(
    initialDate: JalaliDate = JalaliDate.today(),
    selectedDate: JalaliDate?,
    onDateSelected: (JalaliDate) -> Unit,
    daysWithData: Set<String> = emptySet(), // Gregorian dateKey "yyyy-MM-dd"
    modifier: Modifier = Modifier
) {
    var currentMonth by remember { mutableStateOf(JalaliDate(initialDate.year, initialDate.month, 1)) }
    val today = remember { JalaliDate.today() }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
            .padding(16.dp)
            .animateContentSize()
    ) {
        // Header with month/year navigation
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { currentMonth = currentMonth.plusMonths(-1) }, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Default.ChevronRight, contentDescription = "ماه قبل", tint = MaterialTheme.colorScheme.onSurface)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${currentMonth.monthName()} ${JalaliDate.toPersianDigits(currentMonth.year.toString())}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${currentMonth.toGregorianCalendar().get(java.util.Calendar.YEAR)} میلادی",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.sp
                )
            }
            IconButton(onClick = { currentMonth = currentMonth.plusMonths(1) }, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Default.ChevronLeft, contentDescription = "ماه بعد", tint = MaterialTheme.colorScheme.onSurface)
            }
        }

        Spacer(Modifier.height(12.dp))
        DividerPremium()
        Spacer(Modifier.height(12.dp))

        // Weekday header (شنبه to جمعه)
        Row(modifier = Modifier.fillMaxWidth()) {
            JalaliDate.PERSIAN_WEEKDAYS_SHORT.forEach { wd ->
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text(
                        text = wd,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))

        // Days grid
        val firstDayWeekday = currentMonth.weekdayIndexSaturdayBased() // 0=Sat
        val daysInMonth = JalaliDate.daysInMonth(currentMonth.year, currentMonth.month)
        // Build cells: leading empties + days
        val totalCells = firstDayWeekday + daysInMonth
        val rows = (totalCells + 6) / 7

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            for (r in 0 until rows) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (c in 0..6) {
                        val idx = r * 7 + c
                        val dayNum = idx - firstDayWeekday + 1
                        if (dayNum in 1..daysInMonth) {
                            val cellDate = JalaliDate(currentMonth.year, currentMonth.month, dayNum)
                            val isToday = cellDate.isSameDay(today)
                            val isSelected = selectedDate?.isSameDay(cellDate) == true
                            val gregKey = cellDate.toGregorianDateKey()
                            val hasData = daysWithData.contains(gregKey)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        when {
                                            isSelected -> Indigo800
                                            isToday -> Indigo100
                                            else -> Color.Transparent
                                        }
                                    )
                                    .border(
                                        width = if (isToday && !isSelected) 1.5.dp else 0.dp,
                                        color = if (isToday && !isSelected) Indigo500 else Color.Transparent,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { onDateSelected(cellDate) },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = JalaliDate.toPersianDigits(dayNum.toString()),
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = if (isSelected || isToday) FontWeight.SemiBold else FontWeight.Normal,
                                            fontSize = 14.sp
                                        ),
                                        color = when {
                                            isSelected -> Color.White
                                            isToday -> Indigo800
                                            else -> MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                    if (hasData) {
                                        Spacer(Modifier.height(2.dp))
                                        Box(
                                            modifier = Modifier
                                                .size(5.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isSelected) Color.White.copy(alpha = 0.9f) else Indigo500
                                                )
                                        )
                                    }
                                }
                            }
                        } else {
                            Box(modifier = Modifier.weight(1f).aspectRatio(1f))
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = { currentMonth = JalaliDate(JalaliDate.today().year, JalaliDate.today().month, 1) }) {
                Text("امروز", style = MaterialTheme.typography.labelMedium, color = Indigo700)
            }
            Text(
                text = "● روز دارای داده",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp
            )
        }
    }
}
