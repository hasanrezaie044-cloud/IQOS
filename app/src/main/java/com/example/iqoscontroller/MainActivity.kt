package com.example.iqoscontroller

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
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
import com.example.iqoscontroller.ui.theme.IQOSTheme
import com.example.iqoscontroller.viewmodel.AppViewModel

class MainActivity : AppCompatActivity() {

    private val viewModel: AppViewModel by viewModels()
    private var pendingConnectAddress: String? = null

    private val createBackupFileLauncher =
        registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/json")) { uri ->
            if (uri == null) return@registerForActivityResult
            try {
                contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(viewModel.backup.exportJsonString(true).toByteArray(Charsets.UTF_8))
                }
                Toast.makeText(this, "پشتیبان ذخیره شد", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(this, "خطا: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }

    private val createCsvLauncher =
        registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.CreateDocument("text/csv")) { uri ->
            if (uri == null) return@registerForActivityResult
            try {
                val csv = viewModel.backup.exportUsageCsv() + "\n#--- Battery ---\n" + viewModel.backup.exportBatteryCsv()
                contentResolver.openOutputStream(uri)?.use { out -> out.write(csv.toByteArray(Charsets.UTF_8)) }
                Toast.makeText(this, "CSV ذخیره شد", Toast.LENGTH_LONG).show()
            } catch (_: Exception) {}
        }

    private val openBackupFileLauncher =
        registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.OpenDocument()) { uri ->
            if (uri == null) return@registerForActivityResult
            try {
                val text = contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) }
                if (text != null) {
                    val res = viewModel.backup.restoreFromJson(text)
                    Toast.makeText(this, res.messageFa, Toast.LENGTH_LONG).show()
                    viewModel.refreshUsage()
                }
            } catch (e: Exception) {
                Toast.makeText(this, "خطا: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Apply theme early
        val appPrefs = getSharedPreferences("iqos_app_settings", MODE_PRIVATE)
        val settingsManager = SettingsManager(this)
        if (appPrefs.contains("dark_mode") && !appPrefs.contains("theme_mode")) {
            val legacyDark = appPrefs.getBoolean("dark_mode", false)
            settingsManager.themeMode = if (legacyDark) SettingsManager.ThemeMode.DARK else SettingsManager.ThemeMode.SYSTEM
        }
        settingsManager.applyTheme()

        if (appPrefs.getBoolean("background_sync_enabled", false)) {
            try { IqosBackgroundService.start(this) } catch (_: Exception) {}
        }

        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                IQOSTheme(darkTheme = isDarkTheme(appPrefs)) {
                    MainScaffold()
                }
            }
        }
    }

    @Composable
    private fun MainScaffold() {
        val navController = rememberNavController()
        val backStack by navController.currentBackStackEntryAsState()
        val currentRoute = backStack?.destination?.route
        val animationsEnabled by viewModel.settings.animationsEnabledFlow.collectAsState()

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 4.dp,
                    modifier = Modifier
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .clip(RoundedCornerShape(28.dp))
                ) {
                    BottomDestinations.forEach { dest ->
                        val selected = currentRoute == dest.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(dest.route) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.icon,
                                    contentDescription = dest.titleFa
                                )
                            },
                            label = { Text(dest.titleFa, style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        ) { padding ->
            Box(modifier = Modifier.padding(padding)) {
                NavHost(
                    navController = navController,
                    startDestination = Destination.Home.route,
                    enterTransition = {
                        if (animationsEnabled) {
                            fadeIn(tween(240)) + slideInHorizontally(
                                animationSpec = tween(240),
                                initialOffsetX = { it / 18 }
                            )
                        } else EnterTransition.None
                    },
                    exitTransition = {
                        if (animationsEnabled) {
                            fadeOut(tween(160)) + slideOutHorizontally(
                                animationSpec = tween(160),
                                targetOffsetX = { -it / 24 }
                            )
                        } else ExitTransition.None
                    },
                    popEnterTransition = {
                        if (animationsEnabled) {
                            fadeIn(tween(220)) + slideInHorizontally(
                                animationSpec = tween(220),
                                initialOffsetX = { -it / 18 }
                            )
                        } else EnterTransition.None
                    },
                    popExitTransition = {
                        if (animationsEnabled) {
                            fadeOut(tween(160)) + slideOutHorizontally(
                                animationSpec = tween(160),
                                targetOffsetX = { it / 24 }
                            )
                        } else ExitTransition.None
                    }
                ) {
                    composable(Destination.Home.route) {
                        HomeScreen(
                            viewModel = viewModel,
                            onNavigateToSensors = { navController.navigate(Destination.Sensors.route) },
                            onNavigateToHistory = { navController.navigate(Destination.History.route) },
                            onConnectClick = { requestPermissionsAndConnect() },
                            onDisconnectClick = { viewModel.disconnect() }
                        )
                    }
                    composable(Destination.Sensors.route) {
                        SensorsScreen(viewModel = viewModel)
                    }
                    composable(Destination.History.route) {
                        HistoryScreen(viewModel = viewModel)
                    }
                    composable(Destination.Settings.route) {
                        SettingsScreen(
                            viewModel = viewModel,
                            onNavigateToConnection = { navController.navigate("connection") }
                        )
                    }
                    composable("connection") {
                        ConnectionScreen(
                            viewModel = viewModel,
                            onRequestPermissions = { requestPermissionsAndConnect() },
                            hasPermissions = hasBlePermissions()
                        )
                    }
                }
            }
        }
    }

    private fun isDarkTheme(prefs: android.content.SharedPreferences): Boolean {
        val mode = prefs.getString("theme_mode", null)
        return when (mode) {
            "dark" -> true
            "light" -> false
            "system" -> {
                val night = resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK
                night == android.content.res.Configuration.UI_MODE_NIGHT_YES
            }
            "DARK" -> true
            "LIGHT" -> false
            null -> androidx.appcompat.app.AppCompatDelegate.getDefaultNightMode() == androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES
            else -> {
                val night = resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK
                night == android.content.res.Configuration.UI_MODE_NIGHT_YES
            }
        }
    }

    private fun hasBlePermissions(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            checkSelfPermission(Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED &&
            checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED
        } else {
            checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun requestPermissionsAndConnect() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val scanGranted = checkSelfPermission(Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED
            val connectGranted = checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED
            if (scanGranted && connectGranted) {
                val addr = pendingConnectAddress
                pendingConnectAddress = null
                if (addr != null) viewModel.connectToDevice(addr) else viewModel.startConnection()
            } else {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT), 101)
            }
        } else {
            val locGranted = checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
            if (locGranted) {
                val addr = pendingConnectAddress
                pendingConnectAddress = null
                if (addr != null) viewModel.connectToDevice(addr) else viewModel.startConnection()
            } else {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.BLUETOOTH, Manifest.permission.BLUETOOTH_ADMIN, Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION), 101)
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 102)
            }
        }
    }

    fun connectToSavedDevice(address: String) {
        pendingConnectAddress = address
        requestPermissionsAndConnect()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 101) {
            if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                val addr = pendingConnectAddress
                pendingConnectAddress = null
                if (addr != null) viewModel.connectToDevice(addr) else viewModel.startConnection()
            } else {
                pendingConnectAddress = null
                Toast.makeText(this, "مجوزهای بلوتوث داده نشده است.", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // Preserve BLE connection if background sync enabled; ViewModel handles listener removal
    }
}
