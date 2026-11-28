package com.example.iqoscontroller.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.iqoscontroller.BackupManager
import com.example.iqoscontroller.DeviceRegistry
import com.example.iqoscontroller.DeviceSnapshot
import com.example.iqoscontroller.DeviceState
import com.example.iqoscontroller.IqosConnectionManager
import com.example.iqoscontroller.IqosTransport
import com.example.iqoscontroller.SettingsManager
import com.example.iqoscontroller.UsageTracker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val connectionManager = IqosConnectionManager.getInstance(appContext)
    private val usageTracker = UsageTracker(appContext)
    private val settingsManager = SettingsManager(appContext)
    private val deviceRegistry = DeviceRegistry(appContext)
    private val backupManager = BackupManager(appContext)

    private val _snapshot = MutableStateFlow(connectionManager.snapshot)
    val snapshot: StateFlow<DeviceSnapshot> = _snapshot.asStateFlow()

    private val _connectionState = MutableStateFlow(DeviceState.DISCONNECTED)
    val connectionState: StateFlow<DeviceState> = _connectionState.asStateFlow()

    private val _transportType = MutableStateFlow(IqosTransport.Type.NONE)
    val transportType: StateFlow<IqosTransport.Type> = _transportType.asStateFlow()

    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    private val _rssi = MutableStateFlow<Int?>(null)
    val rssi: StateFlow<Int?> = _rssi.asStateFlow()

    private val _usageStats = MutableStateFlow(usageTracker.getStats())
    val usageStats: StateFlow<UsageTracker.UsageStats> = _usageStats.asStateFlow()

    private val _weeklyTrend = MutableStateFlow(usageTracker.getLast7DaysTrend())
    val weeklyTrend: StateFlow<List<UsageTracker.DailyBar>> = _weeklyTrend.asStateFlow()

    val settings: SettingsManager get() = settingsManager
    val registry: DeviceRegistry get() = deviceRegistry
    val backup: BackupManager get() = backupManager
    val tracker: UsageTracker get() = usageTracker
    val connection: IqosConnectionManager get() = connectionManager

    private val listener = object : IqosConnectionManager.Listener {
        override fun onStateChanged(state: DeviceState, transportType: IqosTransport.Type) {
            _connectionState.value = state
            _isConnected.value = connectionManager.isConnected()
            _transportType.value = transportType
            _snapshot.value = connectionManager.snapshot
            _rssi.value = connectionManager.snapshot.rssi
        }
        override fun onSnapshotUpdated(snapshot: DeviceSnapshot) {
            _snapshot.value = snapshot
            _rssi.value = snapshot.rssi
            _isConnected.value = connectionManager.isConnected()
        }
        override fun onPuffCountReceived(totalPuffs: Int) {
            val stats = usageTracker.recordReading(totalPuffs)
            _usageStats.value = stats
            _weeklyTrend.value = usageTracker.getLast7DaysTrend()
            _snapshot.value = connectionManager.snapshot
        }
        override fun onBatteryReceived(batteryPercent: Int, batteryVoltage: Float?) {
            _snapshot.value = connectionManager.snapshot
        }
        override fun onError(message: String) {
            _snapshot.value = connectionManager.snapshot
        }
    }

    init {
        _snapshot.value = connectionManager.snapshot
        _connectionState.value = connectionManager.snapshot.state
        _isConnected.value = connectionManager.isConnected()
        connectionManager.addListener(listener)
        refreshUsage()
    }

    fun refreshUsage() {
        _usageStats.value = usageTracker.getStats()
        _weeklyTrend.value = usageTracker.getLast7DaysTrend()
    }

    fun refreshSnapshot() {
        _snapshot.value = connectionManager.snapshot
        _isConnected.value = connectionManager.isConnected()
        _rssi.value = connectionManager.snapshot.rssi
    }

    override fun onCleared() {
        connectionManager.removeListener(listener)
        super.onCleared()
    }

    fun requestPermissionsAndConnect(onNeedPermission: () -> Unit) {
        // Actual permission logic handled in Activity; ViewModel just triggers connect if already granted
    }

    fun startConnection() {
        connectionManager.startConnection()
    }

    fun disconnect() {
        connectionManager.disconnect()
    }

    fun connectToDevice(address: String) {
        connectionManager.connectToDevice(address)
    }

    fun refreshFullSnapshot() {
        connectionManager.refreshFullSnapshot()
    }

    fun getHourlyBreakdown(dateKey: String) = usageTracker.getHourlyBreakdownForDate(dateKey)
    fun getTodaySessions() = usageTracker.getTodaySessions()
    fun getPeakInsight() = usageTracker.getPeakHourInsight()
    fun resetHistory() {
        usageTracker.resetHistory()
        refreshUsage()
    }
}
