package com.example.iqoscontroller

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.Calendar

/**
 * Maintenance history and reminders.
 * All entries are manual records — never auto-generated as "you should use more".
 * Reminders are purely for cleaning / upkeep.
 */
class MaintenanceManager(context: Context) {

    private val prefs = context.getSharedPreferences("iqos_maintenance", Context.MODE_PRIVATE)
    private val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val timeFmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)

    data class MaintenanceEntry(
        val id: Long,
        val timestamp: Long,
        val type: String,
        val notes: String
    )

    data class Reminder(
        val id: Long,
        val title: String,
        val intervalDays: Int,
        val lastDoneAt: Long?,
        val enabled: Boolean
    )

    companion object {
        private const val KEY_ENTRIES = "maintenance_entries"
        private const val KEY_REMINDERS = "maintenance_reminders"
    }

    @Synchronized
    fun addEntry(type: String, notes: String = ""): MaintenanceEntry {
        val entries = loadEntries().toMutableList()
        val e = MaintenanceEntry(System.currentTimeMillis(), System.currentTimeMillis(), type, notes)
        entries.add(e)
        saveEntries(entries)
        return e
    }

    @Synchronized
    fun getEntries(): List<MaintenanceEntry> = loadEntries().sortedByDescending { it.timestamp }

    fun getLastMaintenance(): MaintenanceEntry? = getEntries().firstOrNull()

    fun getLastMaintenanceDate(): String? = getLastMaintenance()?.let { timeFmt.format(Date(it.timestamp)) }

    @Synchronized
    fun deleteEntry(id: Long) {
        saveEntries(loadEntries().filterNot { it.id == id })
    }

    // Reminders
    @Synchronized
    fun setReminder(title: String, intervalDays: Int, enabled: Boolean = true): Reminder {
        val list = loadReminders().toMutableList()
        val existingIdx = list.indexOfFirst { it.title == title }
        val r = Reminder(
            id = if (existingIdx >= 0) list[existingIdx].id else System.currentTimeMillis(),
            title = title,
            intervalDays = intervalDays.coerceIn(1, 365),
            lastDoneAt = if (existingIdx >= 0) list[existingIdx].lastDoneAt else null,
            enabled = enabled
        )
        if (existingIdx >= 0) list[existingIdx] = r else list.add(r)
        saveReminders(list)
        return r
    }

    fun getReminders(): List<Reminder> = loadReminders()

    fun getDueReminders(): List<Reminder> {
        return loadReminders().filter { r ->
            if (!r.enabled) return@filter false
            if (r.lastDoneAt == null) return@filter true
            val due = r.lastDoneAt + r.intervalDays * 24 * 3600 * 1000L
            System.currentTimeMillis() >= due
        }
    }

    @Synchronized
    fun markReminderDone(title: String) {
        val list = loadReminders().toMutableList()
        val idx = list.indexOfFirst { it.title == title }
        if (idx >= 0) {
            list[idx] = list[idx].copy(lastDoneAt = System.currentTimeMillis())
            saveReminders(list)
            // also log as maintenance
            addEntry(title, "انجام از طریق یادآور")
        }
    }

    @Synchronized
    fun clearAll() {
        prefs.edit().remove(KEY_ENTRIES).remove(KEY_REMINDERS).apply()
    }

    fun toPlainText(): String {
        val entries = getEntries()
        if (entries.isEmpty()) return "هیچ سابقه نگهداری ثبت نشده است."
        return buildString {
            appendLine("سوابق نگهداری IQOS")
            entries.forEach { e ->
                appendLine("${timeFmt.format(Date(e.timestamp))} — ${e.type} ${if (e.notes.isNotBlank()) "(${e.notes})" else ""}")
            }
            appendLine("---")
            appendLine("یادآورها:")
            loadReminders().forEach { r ->
                appendLine("${r.title}: هر ${r.intervalDays} روز | ${if (r.enabled) "فعال" else "غیرفعال"} | آخرین: ${r.lastDoneAt?.let { timeFmt.format(Date(it)) } ?: "—"}")
            }
        }
    }

    fun toCsv(): String {
        val sb = StringBuilder("id,datetime,type,notes\n")
        getEntries().forEach { e -> sb.append("${e.id},${timeFmt.format(Date(e.timestamp))},\"${e.type}\",\"${e.notes}\"\n") }
        return sb.toString()
    }

    private fun loadEntries(): List<MaintenanceEntry> {
        val raw = prefs.getString(KEY_ENTRIES, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                MaintenanceEntry(o.getLong("id"), o.getLong("ts"), o.optString("type", ""), o.optString("notes", ""))
            }
        } catch (_: Exception) { emptyList() }
    }

    private fun saveEntries(list: List<MaintenanceEntry>) {
        val arr = JSONArray()
        list.forEach { e ->
            val o = JSONObject()
            o.put("id", e.id); o.put("ts", e.timestamp); o.put("type", e.type); o.put("notes", e.notes)
            arr.put(o)
        }
        prefs.edit().putString(KEY_ENTRIES, arr.toString()).apply()
    }

    private fun loadReminders(): List<Reminder> {
        val raw = prefs.getString(KEY_REMINDERS, null) ?: return defaultReminders()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                Reminder(o.getLong("id"), o.getString("title"), o.getInt("intervalDays"), if (o.has("lastDoneAt")) o.getLong("lastDoneAt") else null, o.optBoolean("enabled", true))
            }
        } catch (_: Exception) { defaultReminders() }
    }

    private fun saveReminders(list: List<Reminder>) {
        val arr = JSONArray()
        list.forEach { r ->
            val o = JSONObject()
            o.put("id", r.id); o.put("title", r.title); o.put("intervalDays", r.intervalDays)
            if (r.lastDoneAt != null) o.put("lastDoneAt", r.lastDoneAt)
            o.put("enabled", r.enabled)
            arr.put(o)
        }
        prefs.edit().putString(KEY_REMINDERS, arr.toString()).apply()
    }

    private fun defaultReminders(): List<Reminder> = listOf(
        Reminder(1, "تمیز کردن هولدر", 7, null, false),
        Reminder(2, "تمیز کردن پاکت شارژر", 14, null, false)
    )
}
