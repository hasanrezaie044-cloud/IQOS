package com.example.iqoscontroller.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Destination(val route: String, val titleFa: String, val icon: ImageVector, val selectedIcon: ImageVector) {
    object Home : Destination("home", "داشبورد", Icons.Outlined.Dashboard, Icons.Filled.Dashboard)
    object History : Destination("history", "آمار", Icons.Outlined.BarChart, Icons.Filled.BarChart)
    object Sensors : Destination("sensors", "دستگاه", Icons.Outlined.Tune, Icons.Filled.Tune)
    object Store : Destination("store", "فروشگاه", Icons.Outlined.Storefront, Icons.Filled.Storefront)
    object Settings : Destination("settings", "تنظیمات", Icons.Outlined.Settings, Icons.Filled.Settings)

    companion object {
        val Device: Destination get() = Sensors
        val Stats: Destination get() = History
    }
}

val BottomDestinations = listOf(
    Destination.Home,
    Destination.History,
    Destination.Sensors,
    Destination.Store,
    Destination.Settings
)
