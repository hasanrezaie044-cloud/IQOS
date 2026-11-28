package com.example.iqoscontroller

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

/**
 * Lightweight local anomaly detection — no ML, no network, just heuristics over recorded history.
 * Explains why it flagged something and distinguishes confirmed error vs possible warning.
 */
class AnomalyDetector(private val context: android.content.Context) {

    enum class Severity(val labelFa: String) { WARNING("هشدار احتمالی"), ERROR("خطای تأییدشده") }

    data class Finding(
        val severity: Severity,
        val title: String,
        val explanation: String,
        val suggestion: String,
        val category: String
    )

    private val dateFmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)

    fun analyze(): List<Finding> {
        val findings = mutableListOf<Finding>()
        findings += analyzeBattery()
        findings += analyzeBle()
        findings += analyzeCommands()
        findings += analyzeUsageSpike()
        return findings
    }

    private fun analyzeBattery(): List<Finding> {
        val tracker = BatteryHistoryTracker(context)
        val readings = tracker.getReadings()
        val anomalies = mutableListOf<Finding>()

        if (tracker.hasAbnormalDrain()) {
            anomalies.add(
                Finding(
                    Severity.WARNING,
                    "تخلیه سریع باتری",
                    "ولتاژ باتری با سرعت بیش از حد معمول افت کرده است (بیش از 150mV در ساعت در چند ساعت اخیر). این می‌تواند نشانه تخلیه غیرعادی یا ناسازگاری شارژر باشد. این یک تخمین است، نه اندازه‌گیری رسمی سلامت باتری.",
                    "دستگاه را کاملاً شارژ کنید، سپس افت را دوباره بررسی کنید. اگر ادامه داشت، اتصال شارژر را بررسی کنید.",
                    "باتری"
                )
            )
        }

        tracker.voltageAnomalies().forEach { msg ->
            anomalies.add(
                Finding(
                    Severity.WARNING, "نوسان ولتاژ",
                    msg,
                    "اگر مکرر تکرار شود، اتصال کابل/شارژر را بررسی کنید.",
                    "باتری"
                )
            )
        }

        if (readings.size >= 2) {
            val last = readings.last()
            if (last.percentReported != null && last.millivolts != null) {
                val est = IqosResponse.estimatePercentFromVoltage(last.millivolts!! / 1000f)
                if (abs(last.percentReported!! - est) > 30) {
                    anomalies.add(
                        Finding(
                            Severity.WARNING,
                            "تفاوت درصد گزارش‌شده و تخمین ولتاژ",
                            "دستگاه ${last.percentReported}% گزارش می‌کند اما منحنی ولتاژ حدود $est% تخمین می‌زند. تفاوت بیش از 30٪ است — ممکن است الگوریتم داخلی دستگاه با تخمین ساده متفاوت باشد.",
                            "این لزوماً خطا نیست؛ فقط برای اطلاع نمایش داده شده است.",
                            "باتری"
                        )
                    )
                }
            }
        }
        return anomalies
    }

    private fun analyzeBle(): List<Finding> {
        val store = DiagnosticStore(context)
        val all = store.getAll()
        val findings = mutableListOf<Finding>()

        val disconnects = all.filter { it.title.contains("قطع") || (it.category.contains("BLE") && it.severity == DiagnosticStore.Severity.WARNING) }
        if (disconnects.size >= 3) {
            val recent = disconnects.take(5)
            findings.add(
                Finding(
                    Severity.WARNING, "قطع مکرر BLE",
                    "در ${recent.size} رویداد اخیر قطع ارتباط ثبت شده است (آخرین: ${dateFmt.format(Date(recent.first().timestamp))}). تکرار قطعی می‌تواند به تداخل سیگنال یا محدودیت باتری مربوط باشد.",
                    "بلوتوث را ریست کنید، دستگاه را نزدیک نگه دارید، و بهینه‌سازی باتری را برای این اپ غیرفعال کنید.",
                    "اتصال"
                )
            )
        }

        val reconnectFails = all.filter { it.category == "اتصال مجدد" && it.detail.contains("ناموفق") }
        if (reconnectFails.size >= 3) {
            findings.add(
                Finding(
                    Severity.ERROR, "تلاش‌های مکرر اتصال مجدد ناموفق",
                    "${reconnectFails.size} تلاش متوالی برای اتصال مجدد ناموفق بود. دستگاه ممکن است خارج از محدوده یا خاموش باشد.",
                    "بررسی کنید دستگاه روشن و در محدوده است.",
                    "اتصال"
                )
            )
        }
        return findings
    }

    private fun analyzeCommands(): List<Finding> {
        val store = DiagnosticStore(context)
        val all = store.getAll()
        val findings = mutableListOf<Finding>()

        val rejected = all.filter { it.category == "فرمان" && it.detail.contains("REJECTED") }
        if (rejected.size >= 2) {
            findings.add(
                Finding(
                    Severity.WARNING, "دستگاه چند فرمان را نپذیرفت",
                    "${rejected.size} فرمان اخیر توسط دستگاه رد شد (آخرین: ${rejected.first().title}). ممکن است فرمان برای این مدل پشتیبانی نشود یا دستگاه در حالت خاصی باشد.",
                    "قابلیت‌های مدل را در برگه گذرنامه بررسی کنید.",
                    "فرمان"
                )
            )
        }

        val timeouts = all.filter { it.detail.contains("TIMEOUT") }
        if (timeouts.size >= 2) {
            findings.add(
                Finding(
                    Severity.WARNING, "پاسخ‌های تأخیری/ناقص",
                    "${timeouts.size} فرمان در انتظار تأیید بی‌پاسخ ماند. ممکن است ارتباط ناپایدار باشد.",
                    "سیگنال RSSI را بررسی کنید.",
                    "فرمان"
                )
            )
        }
        return findings
    }

    private fun analyzeUsageSpike(): List<Finding> {
        val tracker = UsageTracker(context)
        val today = tracker.getStats()
        val baseline = today.userBaselineAvg
        if (baseline > 0 && today.todayPuffs > baseline * 3 && today.todayPuffs > 20) {
            return listOf(
                Finding(
                    Severity.WARNING, "افزایش ناگهانی آمار",
                    "مصرف امروز (${today.todayPuffs}) بیش از 3 برابر میانگین (${baseline.toInt()}) است. ممکن است داده دستگاه ریست شده یا تاریخ اشتباه باشد.",
                    "تاریخ دستگاه و آمار را بررسی کنید.",
                    "مصرف"
                )
            )
        }
        return emptyList()
    }

    fun toPlainText(): String {
        val findings = analyze()
        if (findings.isEmpty()) return "هیچ ناهنجاری قابل‌توجهی شناسایی نشد. وضعیت پایدار است."
        return buildString {
            appendLine("تحلیل ناهنجاری آفلاین — ${dateFmt.format(Date())}")
            findings.forEach { f ->
                appendLine("• [${f.severity.labelFa}] ${f.title} (${f.category})")
                appendLine("  چرا: ${f.explanation}")
                appendLine("  پیشنهاد: ${f.suggestion}")
            }
        }
    }
}
