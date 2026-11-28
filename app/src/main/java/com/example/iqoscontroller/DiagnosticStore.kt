package com.example.iqoscontroller

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Professional diagnostics center: persistent event timeline with severity categorization.
 * Captures BLE errors, disconnections, command results, unknown frames, voltage anomalies etc.
 */
class DiagnosticStore(context: Context) {

    private val prefs = context.getSharedPreferences("iqos_diagnostics", Context.MODE_PRIVATE)
    private val dateFmt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)

    enum class Severity(val labelFa: String, val colorHex: String) {
        INFO("اطلاعات", "#3B82F6"),
        WARNING("هشدار", "#F59E0B"),
        ERROR("خطا", "#EF4444"),
        CRITICAL("بحرانی", "#991B1B")
    }

    data class DiagnosticEvent(
        val timestamp: Long,
        val severity: Severity,
        val category: String,
        val title: String,
        val detail: String,
        val troubleshooting: String? = null
    )

    companion object {
        private const val KEY_EVENTS = "diagnostic_events"
        private const val MAX_EVENTS = 500
    }

    @Synchronized
    fun add(event: DiagnosticEvent) {
        val arr = loadArray()
        val obj = JSONObject().apply {
            put("ts", event.timestamp)
            put("sev", event.severity.name)
            put("cat", event.category)
            put("title", event.title)
            put("detail", event.detail)
            if (event.troubleshooting != null) put("fix", event.troubleshooting)
        }
        arr.put(obj)
        while (arr.length() > MAX_EVENTS) arr.remove(0)
        prefs.edit().putString(KEY_EVENTS, arr.toString()).apply()
    }

    fun add(
        severity: Severity,
        category: String,
        title: String,
        detail: String,
        troubleshooting: String? = null
    ) = add(DiagnosticEvent(System.currentTimeMillis(), severity, category, title, detail, troubleshooting))

    @Synchronized
    fun getAll(): List<DiagnosticEvent> {
        val arr = loadArray()
        return (0 until arr.length()).mapNotNull { i ->
            try {
                val o = arr.getJSONObject(i)
                DiagnosticEvent(
                    timestamp = o.getLong("ts"),
                    severity = Severity.valueOf(o.getString("sev")),
                    category = o.getString("cat"),
                    title = o.getString("title"),
                    detail = o.getString("detail"),
                    troubleshooting = if (o.has("fix")) o.getString("fix") else null
                )
            } catch (_: Exception) { null }
        }.sortedByDescending { it.timestamp }
    }

    fun getBySeverity(sev: Severity): List<DiagnosticEvent> = getAll().filter { it.severity == sev }

    fun countsBySeverity(): Map<Severity, Int> = getAll().groupingBy { it.severity }.eachCount()

    fun toPlainText(): String {
        val events = getAll()
        if (events.isEmpty()) return "هیچ رویداد تشخیصی ثبت نشده است."
        return buildString {
            appendLine("گزارش تشخیصی IQOS — ${dateFmt.format(Date())}")
            appendLine("تعداد کل: ${events.size}")
            Severity.values().forEach { s ->
                appendLine("${s.labelFa}: ${events.count { it.severity == s }}")
            }
            appendLine("---")
            events.take(100).forEach { e ->
                appendLine("[${dateFmt.format(Date(e.timestamp))}] ${e.severity.labelFa} | ${e.category} | ${e.title}")
                appendLine("  جزئیات: ${e.detail}")
                e.troubleshooting?.let { appendLine("  راهکار: $it") }
            }
        }
    }

    fun toCsv(): String {
        val sb = StringBuilder("timestamp,datetime,severity,category,title,detail,fix\n")
        getAll().forEach { e ->
            sb.append("${e.timestamp},${dateFmt.format(Date(e.timestamp))},${e.severity.name},\"${e.category}\",\"${e.title}\",\"${e.detail}\",\"${e.troubleshooting ?: ""}\"\n")
        }
        return sb.toString()
    }

    @Synchronized
    fun clear() { prefs.edit().remove(KEY_EVENTS).apply() }

    // Convenience helpers for known categories
    fun logConnectionError(detail: String) = add(
        Severity.ERROR, "اتصال BLE", "خطای اتصال",
        detail, "بلوتوث را خاموش/روشن کنید، سپس دوباره اسکن کنید. اطمینان دهید دستگاه در محدوده است."
    )
    fun logDisconnection(reason: String) = add(
        Severity.WARNING, "اتصال BLE", "قطع ارتباط",
        reason, "اگر مکرر قطع می‌شود، حالت صرفه‌جویی باتری را برای این اپ غیرفعال کنید."
    )
    fun logCommandResult(result: CommandResult) {
        val sev = when (result.status) {
            CommandResult.Status.CONFIRMED, CommandResult.Status.SENT_UNVERIFIABLE -> Severity.INFO
            CommandResult.Status.REJECTED -> Severity.WARNING
            CommandResult.Status.TIMEOUT, CommandResult.Status.NOT_CONNECTED -> Severity.ERROR
            else -> Severity.WARNING
        }
        add(sev, "فرمان", result.labelFa, "${result.status.name}: ${result.detailFa}")
    }
    fun logUnknownFrame(hex: String, reason: String) = add(
        Severity.INFO, "پروتکل", "فریم ناشناخته", "$reason | $hex",
        "این فریم مستند نشده است. گزارش کامل را برای بررسی ارسال کنید."
    )
    fun logVoltageAnomaly(detail: String) = add(
        Severity.WARNING, "باتری", "ناهنجاری ولتاژ", detail,
        "ولتاژ را در چند ساعت آینده بررسی کنید. اگر ادامه داشت، هولدر را کامل شارژ کنید."
    )
    fun logReconnectionAttempt(n: Int, success: Boolean) = add(
        if (success) Severity.INFO else Severity.WARNING, "اتصال مجدد",
        "تلاش اتصال مجدد #$n", if (success) "موفق" else "ناموفق — تلاش بعدی زمان‌بندی شد",
        if (!success) "دستگاه را نزدیک‌تر نگه دارید." else null
    )

    private fun loadArray(): JSONArray {
        val raw = prefs.getString(KEY_EVENTS, null) ?: return JSONArray()
        return try { JSONArray(raw) } catch (_: Exception) { JSONArray() }
    }
}
