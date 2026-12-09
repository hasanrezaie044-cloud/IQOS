package com.example.iqoscontroller.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Destination(val route: String, val titleFa: String, val icon: ImageVector, val selectedIcon: ImageVector) {
    object Home : Destination("home", "خانه", Icons.Outlined.Home, Icons.Filled.Home)
    object Stats : Destination("history", "آمار", Icons.Outlined.BarChart, Icons.Filled.BarChart)
    object Device : Destination("sensors", "دستگاه", Icons.Outlined.Tune, Icons.Filled.Tune)
    object Store : Destination("settings", "فروشگاه", Icons.Outlined.Storefront, Icons.Filled.Storefront)
}

val BottomDestinations = listOf(Destination.Home, Destination.Stats, Destination.Device, Destination.Store)
