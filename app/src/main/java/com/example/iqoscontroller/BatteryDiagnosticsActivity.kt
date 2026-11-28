package com.example.iqoscontroller
import android.content.Context

import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Dedicated battery diagnostics screen.
 * Shows voltage history, charge%, charging sessions, discharge trends, anomalies, etc.
 * All estimates explicitly labeled as estimates.
 */
class BatteryDiagnosticsActivity : AppCompatActivity() {

    private lateinit var tracker: BatteryHistoryTracker
    private val dateFmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tracker = BatteryHistoryTracker(this)

        val root = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT)
            setBackgroundColor(ContextCompat.getColor(context, R.color.iqos_dark_bg))
        }
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(24))
        }
        root.addView(container)

        // Header
        container.addView(makeTitle("تحلیل باتری و شارژ"))
        container.addView(makeSubtitle("تمام مقادیر از دستگاه خوانده شده‌اند — هیچ مقدار ساختگی نمایش داده نمی‌شود"))

        // Sync with live snapshot if connected
        try {
            val cm = IqosConnectionManager.getInstance(this)
            val snap = cm.snapshot
            if (snap.batteryMillivolts != null || snap.batteryPercent != null) {
                tracker.record(snap.batteryMillivolts, snap.batteryPercent, snap.estimatedPercentFromVoltage, snap.rssi)
            }
        } catch (_: Exception) {}

        val latest = tracker.getLatest()
        if (latest == null) {
            container.addView(makeCard("وضعیت فعلی", "هنوز هیچ خواندن باتری ثبت نشده است. دستگاه را متصل و «بروزرسانی وضعیت» کنید."))
        } else {
            val volts = latest.volts?.let { "%.3f V (%d mV)".format(it, latest.millivolts!!) } ?: "نامشخص"
            val pct = latest.displayPercent?.let { "$it%" } ?: "نامشخص"
            val rssi = latest.rssi?.let { "$it dBm" } ?: "نامشخص"
            container.addView(makeCard("وضعیت فعلی (آخرین خواندن زنده)",
                "ولتاژ: $volts\nدرصد گزارش‌شده: ${latest.percentReported?.let { "$it%" } ?: "—"}\nدرصد تخمینی از ولتاژ: ${latest.percentEstimated?.let { "$it% (تخمین)" } ?: "—"}\nنمایش: $pct\nسیگنال: $rssi\nزمان: ${dateFmt.format(Date(latest.timestamp))}"))
        }

        // Voltage history
        val history = tracker.getVoltageHistory(30)
        if (history.isNotEmpty()) {
            val histText = buildString {
                append("تعداد ${history.size} خواندن آخر:\n")
                history.reversed().forEach { r ->
                    append("${dateFmt.format(Date(r.timestamp))} — ${r.millivolts?.let { "$it mV" } ?: "—"} | ${r.displayPercent?.let { "$it%" } ?: "—"}\n")
                }
            }
            container.addView(makeCard("تاریخچه ولتاژ (آخرین خوانده‌ها)", histText))
        }

        // Charging sessions
        val sessions = tracker.detectChargingSessions()
        if (sessions.isEmpty()) {
            container.addView(makeCard("جلسات شارژ شناسایی‌شده", "هیچ الگوی شارژ واضحی در تاریخچه یافت نشد (نیاز به حداقل 2 خواندن با افزایش ولتاژ/درصد)."))
        } else {
            val sText = sessions.joinToString("\n---\n") { s ->
                "شروع: ${dateFmt.format(Date(s.startTime))} — ${s.startPercent?.let { "$it%" } ?: "—"}\nپایان: ${dateFmt.format(Date(s.endTime))} — ${s.endPercent?.let { "$it%" } ?: "—"}"
            }
            container.addView(makeCard("جلسات شارژ (تخمینی بر اساس روند)", sText + "\n\nتوضیح: تشخیص شارژ بر اساس افزایش هم‌زمان ولتاژ و درصد است — یک تخمین است نه گزارش رسمی شارژر."))
        }

        // Discharge trend
        tracker.estimateRemainingHours()?.let { h ->
            container.addView(makeCard("روند تخلیه (تخمین)", "نرخ تخلیه بر اساس 10 خواندن اخیر محاسبه شد.\nباقی‌مانده تخمینی: %.1f ساعت\n\n⚠ این یک تخمین بر اساس ولتاژ است، نه سلامت رسمی باتری.".format(h)))
        } ?: container.addView(makeCard("روند تخلیه", "داده کافی برای تخمین باقی‌مانده وجود ندارد (حداقل 2 خواندن ولتاژ در بازه زمانی لازم است)."))

        tracker.dischargeTrendFa()?.let { t ->
            container.addView(makeCard("خلاصه تخلیه", t))
        }

        // Anomalies
        val anomalies = tracker.voltageAnomalies()
        if (anomalies.isNotEmpty()) {
            container.addView(makeCard("ناهنجاری‌های ولتاژ ⚠", anomalies.joinToString("\n• ", prefix = "• ")))
        } else {
            container.addView(makeCard("ناهنجاری‌ها", "هیچ پرش یا افت غیرعادی ولتاژ شناسایی نشد."))
        }

        container.addView(makeCard("مقایسه اخیر", tracker.comparisonText()))

        // Limitation disclaimer
        container.addView(makeCard("محدودیت‌ها (شفاف)",
            "• سلامت رسمی باتری (SOH) توسط پروتکل ارائه نمی‌شود — هیچ درصد سلامت کاذبی نمایش داده نمی‌شود.\n• تمام تخمین‌ها بر اساس ولتاژ و با حداقل داده محاسبه می‌شوند و به‌صورت «تخمین» برچسب‌گذاری شده‌اند.\n• اگر دستگاه درصد واقعی را گزارش کند، همان نمایش داده می‌شود (اولویت با مقدار دستگاه)."))

        // Export button
        val btnExport = makeButton("خروجی CSV تاریخچه باتری")
        btnExport.setOnClickListener {
            val csv = tracker.toCsv()
            copyToClipboard("battery_history.csv", csv)
            Toast.makeText(this, "CSV کپی شد (${csv.lines().size} ردیف)", Toast.LENGTH_LONG).show()
        }
        container.addView(btnExport)

        val btnClear = makeButton("پاک کردن تاریخچه باتری", outline = true)
        btnClear.setOnClickListener {
            tracker.clear()
            Toast.makeText(this, "تاریخچه پاک شد", Toast.LENGTH_SHORT).show()
            recreate()
        }
        container.addView(btnClear)

        // Back
        val btnBack = makeButton("بازگشت", outline = true)
        btnBack.setOnClickListener { finish() }
        container.addView(btnBack)

        setContentView(root)
        supportActionBar?.title = "باتری"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun makeTitle(s: String) = TextView(this).apply {
        text = s; textSize = 18f; setTypeface(typeface, android.graphics.Typeface.BOLD)
        setTextColor(ContextCompat.getColor(context, R.color.text_primary))
        setPadding(0, dp(8), 0, dp(4))
    }
    private fun makeSubtitle(s: String) = TextView(this).apply {
        text = s; textSize = 11f; setTextColor(ContextCompat.getColor(context, R.color.text_muted))
        setPadding(0, 0, 0, dp(14))
    }
    private fun makeCard(title: String, body: String) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setBackgroundResource(R.drawable.shape_card_stat)
        setPadding(dp(16), dp(14), dp(16), dp(14))
        val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        lp.topMargin = dp(10)
        layoutParams = lp
        addView(TextView(context).apply { text = title; textSize = 13f; setTypeface(typeface, android.graphics.Typeface.BOLD); setTextColor(ContextCompat.getColor(context, R.color.text_primary)) })
        addView(TextView(context).apply { text = body; textSize = 11f; setTextColor(ContextCompat.getColor(context, R.color.text_secondary)); setPadding(0, dp(6), 0, 0) })
    }
    private fun makeButton(label: String, outline: Boolean = false) = androidx.appcompat.widget.AppCompatButton(this).apply {
        text = label; textSize = 12f
        val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(48))
        lp.topMargin = dp(12)
        layoutParams = lp
        if (outline) {
            setBackgroundResource(R.drawable.shape_button_outline)
            setTextColor(ContextCompat.getColor(context, R.color.text_primary))
        } else {
            setBackgroundResource(R.drawable.shape_button_solid_teal)
            setTextColor(ContextCompat.getColor(context, R.color.iqos_dark_bg))
        }
    }
    private fun copyToClipboard(label: String, text: String) {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
        cm.setPrimaryClip(android.content.ClipData.newPlainText(label, text))
    }
}
