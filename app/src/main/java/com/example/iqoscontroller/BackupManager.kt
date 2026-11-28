package com.example.iqoscontroller

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Complete backup, restore and export system with versioning and validation.
 * Never includes secrets (keystore passwords etc. are not stored in prefs anyway).
 */
class BackupManager(private val context: Context) {

    companion object {
        const val BACKUP_VERSION = 2
        const val BACKUP_VERSION_KEY = "backup_format_version"
    }

    private val dateFmt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)

    data class RestoreResult(val success: Boolean, val messageFa: String)

    /** Builds JSON backup covering settings, device info, diagnostics, maintenance, usage */
    fun createBackupJson(): JSONObject {
        val root = JSONObject()
        root.put(BACKUP_VERSION_KEY, BACKUP_VERSION)
        root.put("app_version", "5.3.0")
        root.put("versionCode", 14)
        root.put("created_at", System.currentTimeMillis())
        root.put("created_at_str", dateFmt.format(Date()))

        // Settings
        val appPrefs = context.getSharedPreferences("iqos_app_settings", Context.MODE_PRIVATE)
        val settings = JSONObject()
        appPrefs.all.forEach { (k, v) -> settings.put(k, v) }
        root.put("settings", settings)

        // Device registry
        val devicePrefs = context.getSharedPreferences("iqos_devices", Context.MODE_PRIVATE)
        val devices = JSONObject()
        devicePrefs.all.forEach { (k, v) -> devices.put(k, v) }
        root.put("devices", devices)

        // Usage history via existing tracker export
        try {
            val usageTracker = UsageTracker(context)
            val backupStr = usageTracker.exportBackupJson()
            val usageRoot = JSONObject(backupStr)
            root.put("usage_history", usageRoot.optJSONObject("history") ?: JSONObject())
            if (usageRoot.has("sessions")) root.put("sessions", usageRoot.getJSONArray("sessions"))
            root.put("usage_preferences", usageRoot.optJSONObject("preferences") ?: JSONObject())
        } catch (_: Exception) {
            root.put("usage_history", JSONObject())
        }

        // Diagnostic history
        val diagPrefs = context.getSharedPreferences("iqos_diagnostics", Context.MODE_PRIVATE)
        root.put("diagnostics", diagPrefs.getString("diagnostic_events", "[]") ?: "[]")

        // Maintenance
        val maintPrefs = context.getSharedPreferences("iqos_maintenance", Context.MODE_PRIVATE)
        root.put("maintenance_entries", maintPrefs.getString("maintenance_entries", "[]") ?: "[]")
        root.put("maintenance_reminders", maintPrefs.getString("maintenance_reminders", "[]") ?: "[]")

        // Battery history
        val battPrefs = context.getSharedPreferences("iqos_battery_history", Context.MODE_PRIVATE)
        root.put("battery_history", battPrefs.getString("readings_json", "[]") ?: "[]")

        // Unknown frame history
        val unknownPrefs = context.getSharedPreferences("iqos_unknown_frame_history", Context.MODE_PRIVATE)
        root.put("unknown_history", unknownPrefs.getString("entries_json", "{}") ?: "{}")

        // Device snapshot metadata (best-effort)
        try {
            val cm = IqosConnectionManager.getInstance(context)
            val snap = cm.snapshot
            val snapObj = JSONObject()
            snapObj.put("model", snap.model.name)
            snapObj.put("address", snap.address ?: "")
            snapObj.put("serial", snap.serialNumber ?: "")
            root.put("last_snapshot_meta", snapObj)
        } catch (_: Exception) {}

        return root
    }

    fun exportJsonString(pretty: Boolean = true): String {
        return if (pretty) createBackupJson().toString(2) else createBackupJson().toString()
    }

    /** Validates and restores from JSON */
    fun restoreFromJson(jsonStr: String): RestoreResult {
        return try {
            val root = JSONObject(jsonStr)
            val version = root.optInt(BACKUP_VERSION_KEY, 1)
            if (version > BACKUP_VERSION) {
                return RestoreResult(false, "نسخه پشتیبان ($version) جدیدتر از اپ ($BACKUP_VERSION) است — به‌روزرسانی کنید.")
            }

            // Validate structure
            if (!root.has("settings") && !root.has("usage_history") && !root.has("devices")) {
                return RestoreResult(false, "فایل پشتیبان معتبر نیست — فیلدهای اصلی یافت نشد.")
            }

            // Settings
            if (root.has("settings")) {
                val s = root.getJSONObject("settings")
                val edit = context.getSharedPreferences("iqos_app_settings", Context.MODE_PRIVATE).edit()
                s.keys().forEach { k ->
                    when (val v = s.get(k)) {
                        is Int -> edit.putInt(k, v)
                        is Boolean -> edit.putBoolean(k, v)
                        is String -> edit.putString(k, v)
                        is Long -> edit.putLong(k, v)
                        is Double -> edit.putFloat(k, v.toFloat())
                    }
                }
                edit.apply()
            }

            // Devices
            if (root.has("devices")) {
                val d = root.getJSONObject("devices")
                val edit = context.getSharedPreferences("iqos_devices", Context.MODE_PRIVATE).edit()
                d.keys().forEach { k -> edit.putString(k, d.get(k).toString()) }
                edit.apply()
            }

            // Usage - delegate to existing tracker
            try {
                val usageRoot = JSONObject()
                if (root.has("usage_history")) usageRoot.put("history", root.getJSONObject("usage_history"))
                if (root.has("sessions")) usageRoot.put("sessions", root.getJSONArray("sessions"))
                if (root.has("usage_preferences")) usageRoot.put("preferences", root.getJSONObject("usage_preferences"))
                usageRoot.put("version", "1.3.3")
                UsageTracker(context).restoreBackupJson(usageRoot.toString())
            } catch (_: Exception) {}

            // Diagnostics
            if (root.has("diagnostics")) {
                val v = root.get("diagnostics")
                val str = if (v is JSONArray) v.toString() else v.toString()
                context.getSharedPreferences("iqos_diagnostics", Context.MODE_PRIVATE).edit().putString("diagnostic_events", str).apply()
            }

            // Maintenance
            if (root.has("maintenance_entries")) {
                context.getSharedPreferences("iqos_maintenance", Context.MODE_PRIVATE).edit()
                    .putString("maintenance_entries", root.get("maintenance_entries").toString()).apply()
            }
            if (root.has("maintenance_reminders")) {
                context.getSharedPreferences("iqos_maintenance", Context.MODE_PRIVATE).edit()
                    .putString("maintenance_reminders", root.get("maintenance_reminders").toString()).apply()
            }

            // Battery
            if (root.has("battery_history")) {
                context.getSharedPreferences("iqos_battery_history", Context.MODE_PRIVATE).edit()
                    .putString("readings_json", root.get("battery_history").toString()).apply()
            }

            // Unknown history
            if (root.has("unknown_history")) {
                context.getSharedPreferences("iqos_unknown_frame_history", Context.MODE_PRIVATE).edit()
                    .putString("entries_json", root.get("unknown_history").toString()).apply()
            }

            RestoreResult(true, "بازیابی با موفقیت انجام شد (فرمت نسخه $version).")
        } catch (e: Exception) {
            RestoreResult(false, "بازیابی ناموفق: ${e.localizedMessage}")
        }
    }

    // CSV exports
    fun exportUsageCsv(): String {
        val tracker = UsageTracker(context)
        val prefs = context.getSharedPreferences("iqos_prefs", Context.MODE_PRIVATE)
        val sb = StringBuilder("date,count\n")
        // Reconstruct from daily_history.json file
        val file = File(context.filesDir, "daily_history.json")
        if (file.exists()) {
            try {
                val obj = JSONObject(file.readText())
                obj.keys().forEach { k ->
                    if (k.endsWith("_puffs")) {
                        val date = k.removeSuffix("_puffs")
                        sb.append("$date,${obj.getInt(k)}\n")
                    }
                }
            } catch (_: Exception) {}
        }
        return sb.toString()
    }

    fun exportDiagnosticsCsv(): String = DiagnosticStore(context).toCsv()

    fun exportBatteryCsv(): String = BatteryHistoryTracker(context).toCsv()

    fun exportMaintenanceCsv(): String = MaintenanceManager(context).toCsv()

    fun validateBackupFile(jsonStr: String): String {
        return try {
            val root = JSONObject(jsonStr)
            val ver = root.optInt(BACKUP_VERSION_KEY, -1)
            if (ver == -1) "هشدار: نسخه پشتیبان مشخص نیست (فایل قدیمی) — ممکن است برخی بخش‌ها ناقص بازیابی شود."
            else if (ver > BACKUP_VERSION) "نامعتبر: نسخه پشتیبان جدیدتر است."
            else "معتبر: نسخه $ver — آماده بازیابی."
        } catch (e: Exception) {
            "نامعتبر: فایل JSON خراب — ${e.message}"
        }
    }
}
