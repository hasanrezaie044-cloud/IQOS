package com.example.iqoscontroller.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Destination(val route: String, val titleFa: String, val icon: ImageVector, val selectedIcon: ImageVector) {
    object Home : Destination("home", "خانه", Icons.Outlined.Home, Icons.Filled.Home)
    // Sensors → دستگاه, History → آمار, Settings → فروشگاه (matches approved screenshot)
    object Sensors : Destination("sensors", "دستگاه", Icons.Outlined.Tune, Icons.Filled.Tune)
    object History : Destination("history", "آمار", Icons.Outlined.BarChart, Icons.Filled.BarChart)
    object Settings : Destination("settings", "فروشگاه", Icons.Outlined.Storefront, Icons.Filled.Storefront)

    // New canonical names (aliases) for readability — same routes
    companion object {
        val Device: Destination get() = Sensors
        val Stats: Destination get() = History
        val Store: Destination get() = Settings
    }
}

val BottomDestinations = listOf(Destination.Home, Destination.History, Destination.Sensors, Destination.Settings)
