package com.example.iqoscontroller

import android.app.AlertDialog
import android.os.Bundle
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MaintenanceActivity : AppCompatActivity() {

    private lateinit var manager: MaintenanceManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        manager = MaintenanceManager(this)

        val root = ScrollView(this).apply { setBackgroundColor(ContextCompat.getColor(context, R.color.iqos_dark_bg)) }
        val container = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(16), dp(16), dp(24)) }
        root.addView(container)

        container.addView(makeHeader("نگهداری و یادآورها", "سوابق تمیزکاری و یادآورهای اختیاری — هیچ اعلان اجباری مصرفی وجود ندارد"))

        // Add maintenance record
        val btnAdd = makeButton("ثبت نگهداری جدید")
        btnAdd.setOnClickListener { showAddDialog(container) }
        container.addView(btnAdd)

        // Reminder setup
        val btnReminder = makeButton("تنظیم یادآور", outline = true)
        btnReminder.setOnClickListener { showReminderDialog(container) }
        container.addView(btnReminder)

        // Last maintenance
        val last = manager.getLastMaintenance()
        container.addView(makeCard("آخرین نگهداری", last?.let { "${SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(it.timestamp))} — ${it.type} ${if (it.notes.isNotBlank()) "(${it.notes})" else ""}" } ?: "هنوز ثبتی وجود ندارد"))

        // Due reminders
        val due = manager.getDueReminders()
        if (due.isNotEmpty()) {
            container.addView(makeCard("یادآورهای سررسیده ⚠", due.joinToString("\n") { "${it.title} — هر ${it.intervalDays} روز" }))
        }

        // History
        val historyCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundResource(R.drawable.shape_card_stat)
            setPadding(dp(16), dp(14), dp(16), dp(14))
            val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            lp.topMargin = dp(12); layoutParams = lp
        }
        historyCard.addView(TextView(this@MaintenanceActivity).apply { text = "تاریخچه نگهداری"; textSize = 13f; setTypeface(typeface, android.graphics.Typeface.BOLD); setTextColor(ContextCompat.getColor(this@MaintenanceActivity, R.color.text_primary)) })
        val entries = manager.getEntries()
        if (entries.isEmpty()) {
            historyCard.addView(TextView(this@MaintenanceActivity).apply { text = "هنوز سابقه‌ای وجود ندارد."; textSize = 11f; setTextColor(ContextCompat.getColor(this@MaintenanceActivity, R.color.text_muted)); setPadding(0, dp(6), 0, 0) })
        } else {
            entries.take(30).forEach { e ->
                val line = TextView(this@MaintenanceActivity).apply {
                    text = "${SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(e.timestamp))} — ${e.type} ${if (e.notes.isNotBlank()) "(${e.notes})" else ""}"
                    textSize = 11f; setTextColor(ContextCompat.getColor(this@MaintenanceActivity, R.color.text_secondary)); setPadding(0, dp(4), 0, dp(4))
                }
                line.setOnLongClickListener {
                    AlertDialog.Builder(this@MaintenanceActivity).setTitle("حذف").setMessage("حذف این سابقه؟").setPositiveButton("حذف") { _, _ -> manager.deleteEntry(e.id); recreate() }.setNegativeButton("لغو", null).show()
                    true
                }
                historyCard.addView(line)
            }
        }
        container.addView(historyCard)

        // Reminders list
        val remCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundResource(R.drawable.shape_card_stat)
            setPadding(dp(16), dp(14), dp(16), dp(14))
            val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            lp.topMargin = dp(12); layoutParams = lp
        }
        remCard.addView(TextView(this@MaintenanceActivity).apply { text = "یادآورها"; textSize = 13f; setTypeface(typeface, android.graphics.Typeface.BOLD); setTextColor(ContextCompat.getColor(this@MaintenanceActivity, R.color.text_primary)) })
        manager.getReminders().forEach { r ->
            remCard.addView(TextView(this@MaintenanceActivity).apply {
                text = "${r.title} — هر ${r.intervalDays} روز — ${if (r.enabled) "فعال" else "غیرفعال"} — آخرین: ${r.lastDoneAt?.let { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(it)) } ?: "—"}"
                textSize = 11f; setTextColor(ContextCompat.getColor(this@MaintenanceActivity, R.color.text_secondary)); setPadding(0, dp(4), 0, 0)
            })
        }
        container.addView(remCard)

        // Export
        val btnCsv = makeButton("CSV سوابق نگهداری", outline = true)
        btnCsv.setOnClickListener {
            copyToClipboard("maintenance.csv", manager.toCsv())
            Toast.makeText(this, "CSV کپی شد", Toast.LENGTH_SHORT).show()
        }
        container.addView(btnCsv)

        val btnBack = makeButton("بازگشت", outline = true)
        btnBack.setOnClickListener { finish() }
        container.addView(btnBack)

        setContentView(root)
        supportActionBar?.title = "نگهداری"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    private fun showAddDialog(container: LinearLayout) {
        val inputType = EditText(this).apply { hint = "نوع (مثال: تمیز کردن هولدر)"; setPadding(dp(12), dp(8), dp(12), dp(8)) }
        val inputNotes = EditText(this).apply { hint = "توضیحات (اختیاری)"; setPadding(dp(12), dp(8), dp(12), dp(8)) }
        val lay = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(8), dp(16), dp(8)); addView(inputType); addView(inputNotes) }
        AlertDialog.Builder(this).setTitle("ثبت نگهداری").setView(lay)
            .setPositiveButton("ثبت") { _, _ ->
                val type = inputType.text.toString().trim()
                if (type.isEmpty()) { Toast.makeText(this, "نوع را وارد کنید", Toast.LENGTH_SHORT).show(); return@setPositiveButton }
                manager.addEntry(type, inputNotes.text.toString().trim())
                Toast.makeText(this, "ثبت شد", Toast.LENGTH_SHORT).show()
                recreate()
            }.setNegativeButton("لغو", null).show()
    }

    private fun showReminderDialog(container: LinearLayout) {
        val inputTitle = EditText(this).apply { hint = "عنوان یادآور"; setPadding(dp(12), dp(8), dp(12), dp(8)) }
        val inputDays = EditText(this).apply { hint = "فاصله (روز)"; inputType = android.text.InputType.TYPE_CLASS_NUMBER; setPadding(dp(12), dp(8), dp(12), dp(8)) }
        val lay = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(8), dp(16), dp(8)); addView(inputTitle); addView(inputDays) }
        AlertDialog.Builder(this).setTitle("یادآور جدید").setView(lay)
            .setPositiveButton("ذخیره") { _, _ ->
                val title = inputTitle.text.toString().trim()
                val days = inputDays.text.toString().toIntOrNull() ?: 7
                if (title.isEmpty()) { Toast.makeText(this, "عنوان لازم است", Toast.LENGTH_SHORT).show(); return@setPositiveButton }
                manager.setReminder(title, days, true)
                Toast.makeText(this, "یادآور ذخیره شد", Toast.LENGTH_SHORT).show()
                recreate()
            }.setNegativeButton("لغو", null).show()
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun makeHeader(t: String, s: String) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL; setPadding(dp(4), dp(8), dp(4), dp(12))
        addView(TextView(context).apply { text = t; textSize = 18f; setTypeface(typeface, android.graphics.Typeface.BOLD); setTextColor(ContextCompat.getColor(context, R.color.text_primary)) })
        addView(TextView(context).apply { text = s; textSize = 11f; setTextColor(ContextCompat.getColor(context, R.color.text_muted)); setPadding(0, dp(4), 0, 0) })
    }
    private fun makeCard(title: String, body: String) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL; setBackgroundResource(R.drawable.shape_card_stat); setPadding(dp(16), dp(14), dp(16), dp(14))
        val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT); lp.topMargin = dp(10); layoutParams = lp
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
