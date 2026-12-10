package com.example.iqoscontroller

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.iqoscontroller.ui.navigation.BottomDestinations
import com.example.iqoscontroller.ui.navigation.Destination
import com.example.iqoscontroller.ui.screens.ConnectionScreen
import com.example.iqoscontroller.ui.screens.HistoryScreen
import com.example.iqoscontroller.ui.screens.HomeScreen
import com.example.iqoscontroller.ui.screens.SensorsScreen
import com.example.iqoscontroller.ui.screens.SettingsScreen
import com.example.iqoscontroller.ui.screens.StoreScreen
import com.example.iqoscontroller.ui.theme.IQOSTheme

class MainActivity : AppCompatActivity() {

    private val viewModel: com.example.iqoscontroller.viewmodel.AppViewModel by viewModels()
    private var pendingConnectAddress: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 6.3 Immersive — hide system status bar ( clock / WiFi / signal ) for full-screen premium feel
        WindowCompat.setDecorFitsSystemWindows(window, false)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
        window.statusBarColor = Color.Transparent.toArgb()
        window.navigationBarColor = Color.Transparent.toArgb()
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.statusBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }

        val appPrefs = getSharedPreferences("iqos_app_settings", MODE_PRIVATE)
        val settingsManager = SettingsManager(this)
        if (appPrefs.contains("dark_mode") && !appPrefs.contains("theme_mode")) {
            val legacyDark = appPrefs.getBoolean("dark_mode", false)
            settingsManager.themeMode = if (legacyDark) SettingsManager.ThemeMode.DARK else SettingsManager.ThemeMode.SYSTEM
        }
        settingsManager.applyTheme()
        if (appPrefs.getBoolean("background_sync_enabled", false)) { try { IqosBackgroundService.start(this) } catch (_: Exception) {} }

        setContent {
            val accent by viewModel.settings.accentFlow.collectAsState()
            val accentColor = try { androidx.compose.ui.graphics.Color(android.graphics.Color.parseColor(accent.colorHex)) } catch (_: Exception) { androidx.compose.ui.graphics.Color(0xFF3B82F6) }
            androidx.compose.runtime.CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                IQOSTheme(darkTheme = isDarkTheme(appPrefs), accentColor = accentColor) { MainScaffold() }
            }
        }
    }

    @Composable
    private fun MainScaffold() {
        val navController = rememberNavController()
        val backStack by navController.currentBackStackEntryAsState()
        val currentRoute = backStack?.destination?.route
        val animationsEnabled by viewModel.settings.animationsEnabledFlow.collectAsState()
        val lastResult by viewModel.lastCommandResult.collectAsState()
        val lastError by viewModel.lastError.collectAsState()
        val snackbarHost = remember { SnackbarHostState() }

        // Surface command results as snackbar (in addition to in-screen banner)
        LaunchedEffect(lastResult) {
            lastResult?.let { if (!it.isSuccess) snackbarHost.showSnackbar(it.messageFa(), withDismissAction = true) }
        }
        LaunchedEffect(lastError) {
            lastError?.let { snackbarHost.showSnackbar(it, withDismissAction = true) }
        }

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarHost) },
            bottomBar = {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .shadow(24.dp, RoundedCornerShape(28.dp), clip = false)
                        .clip(RoundedCornerShape(28.dp)),
                    color = Color.White,
                    tonalElevation = 2.dp,
                    shadowElevation = 0.dp,
                    border = androidx.compose.foundation.BorderStroke(1.dp, com.example.iqoscontroller.ui.theme.LightOutline.copy(alpha=0.9f))
                ) {
                    NavigationBar(
                        containerColor = Color.White,
                        tonalElevation = 0.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        BottomDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navController.navigate(dest.route) { popUpTo(navController.graph.startDestinationId) { saveState = true }; launchSingleTop = true; restoreState = true } },
                                icon = { Icon(imageVector = if (selected) dest.selectedIcon else dest.icon, contentDescription = dest.titleFa, tint = if (selected) com.example.iqoscontroller.ui.theme.AccentSage else com.example.iqoscontroller.ui.theme.LightOnSurfaceVariant) },
                                label = { Text(dest.titleFa, style = MaterialTheme.typography.labelSmall, color = if (selected) com.example.iqoscontroller.ui.theme.AccentSage else com.example.iqoscontroller.ui.theme.LightOnSurfaceVariant) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = com.example.iqoscontroller.ui.theme.AccentSage,
                                    selectedTextColor = com.example.iqoscontroller.ui.theme.AccentSage,
                                    indicatorColor = com.example.iqoscontroller.ui.theme.AccentSageLight,
                                    unselectedIconColor = com.example.iqoscontroller.ui.theme.LightOnSurfaceVariant,
                                    unselectedTextColor = com.example.iqoscontroller.ui.theme.LightOnSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }
        ) { padding ->
            Box(modifier = Modifier.padding(padding).padding(bottom = 12.dp)) {
                NavHost(
                    navController = navController, startDestination = Destination.Home.route,
                    enterTransition = { if (animationsEnabled) fadeIn(tween(240)) + slideInHorizontally(tween(240)) { it / 18 } else EnterTransition.None },
                    exitTransition = { if (animationsEnabled) fadeOut(tween(160)) + slideOutHorizontally(tween(160)) { -it / 24 } else ExitTransition.None },
                    popEnterTransition = { if (animationsEnabled) fadeIn(tween(220)) + slideInHorizontally(tween(220)) { -it / 18 } else EnterTransition.None },
                    popExitTransition = { if (animationsEnabled) fadeOut(tween(160)) + slideOutHorizontally(tween(160)) { it / 24 } else ExitTransition.None }
                ) {
                    composable(Destination.Home.route) { HomeScreen(viewModel, onNavigateToSensors = { navController.navigate(Destination.Sensors.route) }, onNavigateToHistory = { navController.navigate(Destination.History.route) }, onConnectClick = { requestPermissionsAndConnect() }, onDisconnectClick = { viewModel.disconnect() }) }
                    composable(Destination.Sensors.route) { SensorsScreen(viewModel = viewModel) }
                    composable(Destination.History.route) { HistoryScreen(viewModel = viewModel) }
                    composable(Destination.Store.route) { StoreScreen() }
                    composable(Destination.Settings.route) { SettingsScreen(viewModel = viewModel, onNavigateToConnection = { navController.navigate("connection") }) }
                    composable("connection") { ConnectionScreen(viewModel = viewModel, onRequestPermissions = { requestPermissionsAndConnect() }, hasPermissions = hasBlePermissions()) }
                }
            }
        }
    }

    private fun isDarkTheme(prefs: android.content.SharedPreferences): Boolean {
        val mode = prefs.getString("theme_mode", null)
        return when (mode) {
            "dark" -> true; "light" -> false
            "system" -> (resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) == android.content.res.Configuration.UI_MODE_NIGHT_YES
            "DARK" -> true; "LIGHT" -> false
            null -> androidx.appcompat.app.AppCompatDelegate.getDefaultNightMode() == androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES
            else -> (resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) == android.content.res.Configuration.UI_MODE_NIGHT_YES
        }
    }

    private fun hasBlePermissions(): Boolean = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        checkSelfPermission(Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED && checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED
    } else checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED

    private fun requestPermissionsAndConnect() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val scanGranted = checkSelfPermission(Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED
            val connectGranted = checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED
            if (scanGranted && connectGranted) {
                val addr = pendingConnectAddress; pendingConnectAddress = null
                if (addr != null) viewModel.connectToDevice(addr) else viewModel.startConnection()
            } else ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT), 101)
        } else {
            val locGranted = checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
            if (locGranted) { val addr = pendingConnectAddress; pendingConnectAddress = null; if (addr != null) viewModel.connectToDevice(addr) else viewModel.startConnection() }
            else ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.BLUETOOTH, Manifest.permission.BLUETOOTH_ADMIN, Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION), 101)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 102)
        }
    }

    fun connectToSavedDevice(address: String) { pendingConnectAddress = address; requestPermissionsAndConnect() }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            WindowInsetsControllerCompat(window, window.decorView).apply {
                hide(WindowInsetsCompat.Type.statusBars())
                systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 101) {
            if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                val addr = pendingConnectAddress; pendingConnectAddress = null
                if (addr != null) viewModel.connectToDevice(addr) else viewModel.startConnection()
            } else { pendingConnectAddress = null; Toast.makeText(this, "مجوزهای بلوتوث داده نشده است.", Toast.LENGTH_LONG).show() }
        }
    }
}
