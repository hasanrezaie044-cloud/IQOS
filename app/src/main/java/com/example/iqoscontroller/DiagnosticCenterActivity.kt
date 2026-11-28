package com.example.iqoscontroller

import android.os.Bundle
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
 * Professional diagnostics center with severity, timeline, explanations and troubleshooting.
 */
class DiagnosticCenterActivity : AppCompatActivity() {

    private lateinit var store: DiagnosticStore
    private val dateFmt = SimpleDateFormat("HH:mm:ss yyyy-MM-dd", Locale.US)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        store = DiagnosticStore(this)

        val root = ScrollView(this).apply { setBackgroundColor(ContextCompat.getColor(context, R.color.iqos_dark_bg)) }
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(24))
        }
        root.addView(container)

        container.addView(makeHeader("مرکز عیب‌یابی حرفه‌ای", "خطاها، قطع‌ها، نتایج فرمان‌ها و فریم‌های ناشناخته — با توضیح و راهکار"))

        // Summary counts
        val counts = store.countsBySeverity()
        val summary = buildString {
            append("اطلاعات: ${counts[DiagnosticStore.Severity.INFO] ?: 0} | ")
            append("هشدار: ${counts[DiagnosticStore.Severity.WARNING] ?: 0} | ")
            append("خطا: ${counts[DiagnosticStore.Severity.ERROR] ?: 0} | ")
            append("بحرانی: ${counts[DiagnosticStore.Severity.CRITICAL] ?: 0}\n")
            append("مجموع: ${store.getAll().size} رویداد")
        }
        container.addView(makeCard("خلاصه وضعیت", summary))

        // Anomaly detection preview
        val anomalies = AnomalyDetector(this).analyze()
        if (anomalies.isNotEmpty()) {
            val anomalyText = anomalies.joinToString("\n\n") { f ->
                "[${f.severity.labelFa}] ${f.title} (${f.category})\nچرا: ${f.explanation}\nپیشنهاد: ${f.suggestion}"
            }
            container.addView(makeCard("تحلیل ناهنجاری محلی ⚡", anomalyText))
        } else {
            container.addView(makeCard("تحلیل ناهنجاری", "وضعیت پایدار — هیچ الگوی مشکوکی یافت نشد."))
        }

        // Filter pills (simple text filter — tap to filter)
        val filterRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            lp.topMargin = dp(10); layoutParams = lp
        }
        var currentFilter: DiagnosticStore.Severity? = null
        fun refreshTimeline() {
            // remove previous timeline if any
            container.findViewWithTag<View>("timeline")?.let { container.removeView(it) }
            val events = if (currentFilter == null) store.getAll() else store.getBySeverity(currentFilter!!)
            val timeline = makeTimeline(events)
            timeline.tag = "timeline"
            container.addView(timeline)
        }

        DiagnosticStore.Severity.values().forEach { sev ->
            val pill = TextView(this).apply {
                text = sev.labelFa; textSize = 10f
                setPadding(dp(10), dp(8), dp(10), dp(8))
                setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                setBackgroundResource(if (currentFilter == sev) R.drawable.shape_filter_pill_selected else R.drawable.shape_filter_pill_unselected)
                setOnClickListener {
                    currentFilter = if (currentFilter == sev) null else sev
                    refreshTimeline()
                    Toast.makeText(this@DiagnosticCenterActivity, if (currentFilter == null) "همه" else sev.labelFa, Toast.LENGTH_SHORT).show()
                }
            }
            val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            lp.marginEnd = dp(6); pill.layoutParams = lp
            filterRow.addView(pill)
        }
        container.addView(filterRow)

        refreshTimeline()

        // Actions
        val btnExport = makeButton("کپی گزارش فنی کامل")
        btnExport.setOnClickListener {
            val report = buildFullReport()
            copyToClipboard("diagnostic", report)
            Toast.makeText(this, "گزارش کپی شد", Toast.LENGTH_SHORT).show()
        }
        container.addView(btnExport)

        val btnCsv = makeButton("CSV تاریخچه تشخیص", outline = true)
        btnCsv.setOnClickListener {
            copyToClipboard("diagnostics.csv", store.toCsv())
            Toast.makeText(this, "CSV کپی شد", Toast.LENGTH_SHORT).show()
        }
        container.addView(btnCsv)

        val btnClear = makeButton("پاک کردن تاریخچه", outline = true)
        btnClear.setOnClickListener {
            store.clear(); Toast.makeText(this, "پاک شد", Toast.LENGTH_SHORT).show(); recreate()
        }
        container.addView(btnClear)

        val btnBack = makeButton("بازگشت", outline = true)
        btnBack.setOnClickListener { finish() }
        container.addView(btnBack)

        setContentView(root)
        supportActionBar?.title = "عیب‌یابی"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }

    private fun makeTimeline(events: List<DiagnosticStore.DiagnosticEvent>): LinearLayout {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundResource(R.drawable.shape_card_stat)
            setPadding(dp(12), dp(12), dp(12), dp(12))
            val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            lp.topMargin = dp(12); layoutParams = lp
        }
        if (events.isEmpty()) {
            box.addView(TextView(this).apply { text = "هیچ رویدادی برای این فیلتر وجود ندارد."; textSize = 11f; setTextColor(ContextCompat.getColor(this@DiagnosticCenterActivity, R.color.text_muted)) })
            return box
        }
        box.addView(TextView(this).apply { text = "خط زمانی (${events.size} رویداد)"; textSize = 12f; setTypeface(typeface, android.graphics.Typeface.BOLD); setTextColor(ContextCompat.getColor(this@DiagnosticCenterActivity, R.color.text_primary)) })
        events.take(80).forEach { e ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(0, dp(8), 0, dp(8))
            }
            val dotColor = when (e.severity) {
                DiagnosticStore.Severity.INFO -> "#3B82F6"
                DiagnosticStore.Severity.WARNING -> "#F59E0B"
                DiagnosticStore.Severity.ERROR -> "#EF4444"
                DiagnosticStore.Severity.CRITICAL -> "#991B1B"
            }
            row.addView(TextView(this).apply {
                text = "${e.severity.labelFa} • ${e.category} • ${dateFmt.format(Date(e.timestamp))}"
                textSize = 10f; setTextColor(android.graphics.Color.parseColor(dotColor))
            })
            row.addView(TextView(this).apply { text = e.title; textSize = 12f; setTypeface(typeface, android.graphics.Typeface.BOLD); setTextColor(ContextCompat.getColor(this@DiagnosticCenterActivity, R.color.text_primary)) })
            row.addView(TextView(this).apply { text = e.detail; textSize = 11f; setTextColor(ContextCompat.getColor(this@DiagnosticCenterActivity, R.color.text_secondary)) })
            e.troubleshooting?.let { fix ->
                row.addView(TextView(this).apply { text = "راهکار: $fix"; textSize = 10f; setTextColor(ContextCompat.getColor(this@DiagnosticCenterActivity, R.color.text_muted)); setPadding(0, dp(4), 0, 0) })
            }
            val divider = View(this).apply { setBackgroundColor(ContextCompat.getColor(this@DiagnosticCenterActivity, R.color.divider_color)); layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(1)).apply { topMargin = dp(6) } }
            row.addView(divider)
            box.addView(row)
        }
        if (events.size > 80) box.addView(TextView(this).apply { text = "… و ${events.size - 80} رویداد دیگر (در CSV کامل موجود است)"; textSize = 10f; setTextColor(ContextCompat.getColor(this@DiagnosticCenterActivity, R.color.text_muted)); setPadding(0, dp(6), 0, 0) })
        return box
    }

    private fun buildFullReport(): String {
        val snapshot = try { IqosConnectionManager.getInstance(this).snapshot } catch (_: Exception) { DeviceSnapshot() }
        return buildString {
            appendLine("گزارش فنی IQOS 5.1.0 — ${SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())}")
            appendLine(snapshot.toPlainText())
            appendLine("\n--- Diagnostics ---\n")
            appendLine(store.toPlainText())
            appendLine("\n--- Anomalies ---\n")
            appendLine(AnomalyDetector(this@DiagnosticCenterActivity).toPlainText())
        }
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun makeHeader(t: String, s: String) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(4), dp(8), dp(4), dp(12))
        addView(TextView(context).apply { text = t; textSize = 18f; setTypeface(typeface, android.graphics.Typeface.BOLD); setTextColor(ContextCompat.getColor(context, R.color.text_primary)) })
        addView(TextView(context).apply { text = s; textSize = 11f; setTextColor(ContextCompat.getColor(context, R.color.text_muted)); setPadding(0, dp(4), 0, 0) })
    }
    private fun makeCard(title: String, body: String) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setBackgroundResource(R.drawable.shape_card_stat)
        setPadding(dp(16), dp(14), dp(16), dp(14))
        val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        lp.topMargin = dp(10); layoutParams = lp
        addView(TextView(context).apply { text = title; textSize = 13f; setTypeface(typeface, android.graphics.Typeface.BOLD); setTextColor(ContextCompat.getColor(context, R.color.text_primary)) })
        addView(TextView(context).apply { text = body; textSize = 11f; setTextColor(ContextCompat.getColor(context, R.color.text_secondary)); setPadding(0, dp(6), 0, 0) })
    }
    private fun makeButton(label: String, outline: Boolean = false) = androidx.appcompat.widget.AppCompatButton(this).apply {
        text = label; textSize = 12f
        val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(48)); lp.topMargin = dp(12); layoutParams = lp
        if (outline) { setBackgroundResource(R.drawable.shape_button_outline); setTextColor(ContextCompat.getColor(context, R.color.text_primary)) }
        else { setBackgroundResource(R.drawable.shape_button_solid_teal); setTextColor(ContextCompat.getColor(context, R.color.iqos_dark_bg)) }
    }
    private fun copyToClipboard(label: String, text: String) {
        val cm = getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager
        cm.setPrimaryClip(android.content.ClipData.newPlainText(label, text))
    }
}
