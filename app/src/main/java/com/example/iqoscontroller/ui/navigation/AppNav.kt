package com.example.iqoscontroller.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Destination(val route: String, val titleFa: String, val icon: ImageVector, val selectedIcon: ImageVector) {
    object Home : Destination("home", "خانه", Icons.Outlined.Home, Icons.Filled.Home)
    object Sensors : Destination("sensors", "حسگرها", Icons.Outlined.Sensors, Icons.Filled.Sensors)
    object History : Destination("history", "تاریخچه", Icons.Outlined.CalendarMonth, Icons.Filled.CalendarMonth)
    object Settings : Destination("settings", "تنظیمات", Icons.Outlined.Settings, Icons.Filled.Settings)
}

val BottomDestinations = listOf(
    Destination.Home,
    Destination.Sensors,
    Destination.History,
    Destination.Settings
)
