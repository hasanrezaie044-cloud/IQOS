package com.example.iqoscontroller.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.iqoscontroller.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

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

    // Operation state for Sensors control center
    private val _pendingOperations = MutableStateFlow<Set<String>>(emptySet())
    val pendingOperations: StateFlow<Set<String>> = _pendingOperations.asStateFlow()

    private val _lastCommandResult = MutableStateFlow<CommandResult?>(null)
    val lastCommandResult: StateFlow<CommandResult?> = _lastCommandResult.asStateFlow()

    private val _lastError = MutableStateFlow<String?>(null)
    val lastError: StateFlow<String?> = _lastError.asStateFlow()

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
            if (state == DeviceState.DISCONNECTED) {
                // Clear pending on disconnect — operation cannot complete
                if (_pendingOperations.value.isNotEmpty()) {
                    _pendingOperations.value = emptySet()
                    _lastError.value = "اتصال قطع شد — عملیات ناتمام ماند"
                }
            }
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
            _lastError.value = message
        }
        override fun onCommandResult(result: CommandResult) {
            _lastCommandResult.value = result
            // Remove from pending — result tag matches VerifiedWrite tag
            _pendingOperations.value = _pendingOperations.value - result.tag
            // Refresh snapshot after confirmed operations
            _snapshot.value = connectionManager.snapshot
            if (!result.isSuccess) {
                _lastError.value = result.messageFa()
            }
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

    // --- Connection ---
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
    fun clearLastResult() {
        _lastCommandResult.value = null
        _lastError.value = null
    }

    // --- Device Controls (Sensors Control Center) ---
    // Each follows 10-step workflow: read current, allow change, send, verify, show state, prevent duplicate, handle disconnect, refresh, explain limitations

    private fun submitOperation(tag: String, block: () -> Unit) {
        if (_pendingOperations.value.contains(tag)) return // prevent duplicate
        if (!connectionManager.isConnected()) {
            _lastCommandResult.value = CommandResult(tag, tag, CommandResult.Status.NOT_CONNECTED, "دستگاه متصل نیست")
            return
        }
        _pendingOperations.value = _pendingOperations.value + tag
        _lastError.value = null
        try {
            block()
        } catch (e: Exception) {
            _pendingOperations.value = _pendingOperations.value - tag
            _lastError.value = e.message
        }
    }

    fun setSmartGesture(enabled: Boolean) = submitOperation("SmartGesture") {
        // Check capability
        val model = connectionManager.snapshot.model
        if (!model.supports(IqosCapability.SMART_GESTURE) && model != IqosDeviceModel.UNKNOWN) {
            _lastCommandResult.value = CommandResult("SmartGesture", "ژست هوشمند", CommandResult.Status.UNSUPPORTED, "این مدل از این قابلیت پشتیبانی نمی‌کند")
            _pendingOperations.value = _pendingOperations.value - "SmartGesture"
            return@submitOperation
        }
        connectionManager.setSmartGesture(enabled)
    }

    fun setAutoStart(enabled: Boolean) = submitOperation("AutoStart") {
        val model = connectionManager.snapshot.model
        if (!model.supports(IqosCapability.AUTO_START) && model != IqosDeviceModel.UNKNOWN) {
            _lastCommandResult.value = CommandResult("AutoStart", "روشن شدن خودکار", CommandResult.Status.UNSUPPORTED, "این مدل از این قابلیت پشتیبانی نمی‌کند")
            _pendingOperations.value = _pendingOperations.value - "AutoStart"
            return@submitOperation
        }
        connectionManager.setAutoStart(enabled)
    }

    fun setPauseMode(enabled: Boolean) = submitOperation("PauseMode") {
        val model = connectionManager.snapshot.model
        if (!model.supports(IqosCapability.PAUSE_MODE) && model != IqosDeviceModel.UNKNOWN) {
            _lastCommandResult.value = CommandResult("PauseMode", "حالت توقف", CommandResult.Status.UNSUPPORTED, "این مدل از این قابلیت پشتیبانی نمی‌کند")
            _pendingOperations.value = _pendingOperations.value - "PauseMode"
            return@submitOperation
        }
        connectionManager.setPauseMode(enabled)
    }

    fun setFlexPuff(enabled: Boolean) = submitOperation("FlexPuff") {
        val model = connectionManager.snapshot.model
        if (!model.supports(IqosCapability.FLEX_PUFF) && model != IqosDeviceModel.UNKNOWN) {
            _lastCommandResult.value = CommandResult("FlexPuff", "فلکس‌پاف", CommandResult.Status.UNSUPPORTED, "این مدل از این قابلیت پشتیبانی نمی‌کند")
            _pendingOperations.value = _pendingOperations.value - "FlexPuff"
            return@submitOperation
        }
        connectionManager.setFlexPuff(enabled)
    }

    fun setFlexBattery(eco: Boolean) = submitOperation("FlexBattery") {
        val model = connectionManager.snapshot.model
        if (!model.supports(IqosCapability.FLEX_BATTERY) && model != IqosDeviceModel.UNKNOWN) {
            _lastCommandResult.value = CommandResult("FlexBattery", "حالت فلکس‌باتری", CommandResult.Status.UNSUPPORTED, "این مدل از این قابلیت پشتیبانی نمی‌کند")
            _pendingOperations.value = _pendingOperations.value - "FlexBattery"
            return@submitOperation
        }
        connectionManager.setFlexBattery(eco)
    }

    fun setBrightness(high: Boolean) = submitOperation("Brightness") {
        connectionManager.setBrightness(high)
    }

    fun setVibrationBurst(on: Boolean) = submitOperation("FindMyDevice") {
        connectionManager.setVibrationBurst(on)
    }

    fun setDeviceLock(locked: Boolean) = submitOperation("DeviceLock") {
        connectionManager.setDeviceLock(locked)
    }

    fun setVibrationSettings(
        whenHeatingStart: Boolean,
        whenStartingToUse: Boolean,
        whenPuffEnd: Boolean,
        whenManuallyTerminated: Boolean,
        whenChargeStart: Boolean?
    ) = submitOperation("VibrationSettings") {
        connectionManager.setVibrationSettings(whenHeatingStart, whenStartingToUse, whenPuffEnd, whenManuallyTerminated, whenChargeStart)
    }

    fun isPending(tag: String): Boolean = _pendingOperations.value.contains(tag)
}
