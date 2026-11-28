package com.example.iqoscontroller

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

/**
 * Battery diagnostics and charging history.
 * Stores timestamped battery readings (voltage + reported percent + source).
 * Provides trend analysis, charging session detection, discharge estimation and anomaly flags.
 * All values come from actual device frames — never invented.
 */
class BatteryHistoryTracker(context: Context) {

    private val prefs = context.getSharedPreferences("iqos_battery_history", Context.MODE_PRIVATE)
    private val dateFmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
    private val dayFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    data class BatteryReading(
        val timestamp: Long,
        val millivolts: Int?,
        val percentReported: Int?,
        val percentEstimated: Int?,
        val rssi: Int?
    ) {
        val volts: Float? get() = millivolts?.let { it / 1000f }
        val displayPercent: Int? get() = percentReported ?: percentEstimated
    }

    data class ChargingSession(
        val startTime: Long,
        val endTime: Long,
        val startPercent: Int?,
        val endPercent: Int?,
        val startVolts: Float?
    )

    companion object {
        private const val KEY_READINGS = "readings_json"
        private const val MAX_READINGS = 500
        // Heuristics
        private const val CHARGE_JUMP_THRESHOLD_MV = 80 // sudden rise suggests plug-in
        private const val DISCHARGE_THRESHOLD_MV_PER_HOUR = 150f // abnormal if faster
    }

    @Synchronized
    fun record(millivolts: Int?, percent: Int?, estimated: Int?, rssi: Int?) {
        if (millivolts == null && percent == null) return
        val arr = loadArray()
        val obj = JSONObject().apply {
            put("ts", System.currentTimeMillis())
            if (millivolts != null) put("mv", millivolts)
            if (percent != null) put("pct", percent)
            if (estimated != null) put("est", estimated)
            if (rssi != null) put("rssi", rssi)
        }
        arr.put(obj)
        // keep bounded
        while (arr.length() > MAX_READINGS) arr.remove(0)
        prefs.edit().putString(KEY_READINGS, arr.toString()).apply()
    }

    @Synchronized
    fun getReadings(): List<BatteryReading> = loadArray().let { arr ->
        (0 until arr.length()).mapNotNull { i ->
            try {
                val o = arr.getJSONObject(i)
                BatteryReading(
                    timestamp = o.getLong("ts"),
                    millivolts = if (o.has("mv")) o.getInt("mv") else null,
                    percentReported = if (o.has("pct")) o.getInt("pct") else null,
                    percentEstimated = if (o.has("est")) o.getInt("est") else null,
                    rssi = if (o.has("rssi")) o.getInt("rssi") else null
                )
            } catch (_: Exception) { null }
        }
    }

    fun getLatest(): BatteryReading? = getReadings().lastOrNull()

    fun getVoltageHistory(limit: Int = 20): List<BatteryReading> =
        getReadings().takeLast(limit)

    /** Detects charging sessions by correlating rising voltage + rising percent over time */
    fun detectChargingSessions(): List<ChargingSession> {
        val readings = getReadings()
        if (readings.size < 2) return emptyList()
        val sessions = mutableListOf<ChargingSession>()
        var sessionStart: BatteryReading? = null
        for (i in 1 until readings.size) {
            val prev = readings[i - 1]
            val cur = readings[i]
            // heuristic: if both voltage and percent rise notably within short window, consider charging
            val dv = if (prev.millivolts != null && cur.millivolts != null) cur.millivolts - prev.millivolts else 0
            val dp = if (prev.displayPercent != null && cur.displayPercent != null) cur.displayPercent!! - prev.displayPercent!! else 0
            val dtHours = (cur.timestamp - prev.timestamp) / 3600000f
            if (dv >= CHARGE_JUMP_THRESHOLD_MV && dp > 0 && dtHours < 2f) {
                if (sessionStart == null) sessionStart = prev
            } else if (sessionStart != null) {
                // gap or flat indicates end
                if (dv < 0 || dp < 0 || dtHours > 1f) {
                    sessions.add(
                        ChargingSession(
                            startTime = sessionStart.timestamp,
                            endTime = prev.timestamp,
                            startPercent = sessionStart.displayPercent,
                            endPercent = prev.displayPercent,
                            startVolts = sessionStart.volts
                        )
                    )
                    sessionStart = null
                }
            }
        }
        sessionStart?.let { s ->
            val last = readings.last()
            sessions.add(ChargingSession(s.timestamp, last.timestamp, s.displayPercent, last.displayPercent, s.volts))
        }
        return sessions
    }

    /** Estimated remaining charge: simple linear based on recent discharge rate */
    fun estimateRemainingHours(): Float? {
        val readings = getReadings().filter { it.millivolts != null }.takeLast(10)
        if (readings.size < 2) return null
        val first = readings.first(); val last = readings.last()
        val deltaMv = (last.millivolts!! - first.millivolts!!).toFloat()
        val deltaHours = (last.timestamp - first.timestamp) / 3600000f
        if (deltaHours <= 0f || deltaMv >= 0) return null // charging or flat
        val dischargeRate = abs(deltaMv / deltaHours) // mV per hour
        if (dischargeRate < 5f) return null
        // assume empty at 3500mV
        val remainingMv = (last.millivolts!! - 3500).coerceAtLeast(0).toFloat()
        return remainingMv / dischargeRate
    }

    fun dischargeTrendFa(): String? {
        val est = estimateRemainingHours() ?: return null
        return when {
            est < 1f -> "تخمین: کمتر از ۱ ساعت تا تخلیه بر اساس روند اخیر (مبنای ولتاژ — تخمینی، نه اندازه‌گیری رسمی)"
            est < 5f -> "تخمین: حدود %.1f ساعت تا تخلیه (بر اساس روند اخیر)".format(est)
            else -> "تخمین: بیش از %.0f ساعت باقی‌مانده (روند پایدار)".format(est)
        }
    }

    /** Returns true if recent discharge is anomalously fast */
    fun hasAbnormalDrain(): Boolean {
        val readings = getReadings().filter { it.millivolts != null }.takeLast(6)
        if (readings.size < 3) return false
        val first = readings.first(); val last = readings.last()
        val deltaHours = (last.timestamp - first.timestamp) / 3600000f
        if (deltaHours <= 0.1f) return false
        val rate = abs((last.millivolts!! - first.millivolts!!) / deltaHours)
        return rate > DISCHARGE_THRESHOLD_MV_PER_HOUR && (last.millivolts!! < first.millivolts!!) 
    }

    fun voltageAnomalies(): List<String> {
        val anomalies = mutableListOf<String>()
        val readings = getReadings()
        if (readings.size < 2) return anomalies
        for (i in 1 until readings.size) {
            val prev = readings[i - 1]; val cur = readings[i]
            if (prev.millivolts != null && cur.millivolts != null) {
                val jump = abs(cur.millivolts - prev.millivolts)
                val dtMin = (cur.timestamp - prev.timestamp) / 60000f
                if (jump > 200 && dtMin < 5) {
                    anomalies.add("${dateFmt.format(Date(cur.timestamp))}: پرش ناگهانی ولتاژ ${prev.millivolts}→${cur.millivolts} mV در ${dtMin.toInt()} دقیقه")
                }
                if (cur.millivolts < 3300 || cur.millivolts > 4350) {
                    anomalies.add("${dateFmt.format(Date(cur.timestamp))}: ولتاژ خارج از محدوده مورد انتظار: ${cur.millivolts} mV")
                }
            }
        }
        if (hasAbnormalDrain()) anomalies.add("تخلیه غیرعادی شناسایی شد — افت سریع ولتاژ در ساعات اخیر")
        return anomalies
    }

    fun clear() { prefs.edit().remove(KEY_READINGS).apply() }

    fun toCsv(): String {
        val sb = StringBuilder("timestamp,datetime,millivolts,volts,percent_reported,percent_estimated,rssi\n")
        getReadings().forEach { r ->
            sb.append("${r.timestamp},${dateFmt.format(Date(r.timestamp))},${r.millivolts ?: ""},${r.volts?.let { "%.3f".format(it)} ?: ""},${r.percentReported ?: ""},${r.percentEstimated ?: ""},${r.rssi ?: ""}\n")
        }
        return sb.toString()
    }

    fun comparisonText(): String {
        val readings = getReadings()
        if (readings.size < 2) return "داده کافی برای مقایسه وجود ندارد."
        val last = readings.last()
        val prev = readings[readings.size - 2]
        val voltDiff = if (last.millivolts != null && prev.millivolts != null) last.millivolts!! - prev.millivolts!! else null
        return buildString {
            append("آخرین خواندن: ${last.millivolts?.let { "$it mV (%.3f V)".format(it/1000f)} ?: "—"} | ${last.displayPercent?.let { "$it%" } ?: "—"}\n")
            if (voltDiff != null) append("تغییر نسبت به قبلی: ${if (voltDiff >=0) "+" else ""}$voltDiff mV\n")
            dischargeTrendFa()?.let { append("$it\n") }
            if (voltDiff == null) append("ولتاژ قبلی در دسترس نیست — مقایسه محدود است")
        }
    }

    private fun loadArray(): JSONArray {
        val raw = prefs.getString(KEY_READINGS, null) ?: return JSONArray()
        return try { JSONArray(raw) } catch (_: Exception) { JSONArray() }
    }
}
