package com.example.iqoscontroller

import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

/**
 * Beautiful device passport screen — shows exactly what was reliably obtained.
 * Unavailable fields are clearly marked as unavailable.
 */
class DevicePassportActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val snapshot = try { IqosConnectionManager.getInstance(this).snapshot } catch (_: Exception) { DeviceSnapshot() }

        val root = ScrollView(this).apply {
            setBackgroundColor(ContextCompat.getColor(context, R.color.iqos_dark_bg))
        }
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(24))
        }
        root.addView(container)

        container.addView(header("گذرنامه دستگاه", snapshot.model.displayName))

        // Identity
        container.addView(sectionTitle("هویت دستگاه"))
        container.addView(infoCard(snapshot))
        container.addView(capabilityCard(snapshot))

        // Connection info
        container.addView(sectionTitle("اطلاعات اتصال"))
        val connBody = buildString {
            append("نوع اتصال: ${snapshot.transport.displayName}\n")
            append("وضعیت: ${snapshot.state.displayNameFa}\n")
            append("آدرس: ${snapshot.address ?: "نامشخص"}\n")
            append("وضعیت جفت‌سازی: ${snapshot.bondState ?: "نامشخص"}\n")
            append("قدرت سیگنال: ${snapshot.signalQualityFa() ?: "نامشخص"}\n")
            append("MTU: ${snapshot.mtu?.let { "$it بایت" } ?: "نامشخص"}\n")
            append("مدت اتصال: ${snapshot.connectedForFa() ?: "نامشخص"}\n")
            append("نام دستگاه: ${snapshot.deviceName ?: "نامشخص"}\n")
        }
        container.addView(makeCard("ارتباط", connBody))

        // First connection
        val firstConn = getSharedPreferences("iqos_app_settings", MODE_PRIVATE).getLong("first_connection_ts", 0L)
        val firstStr = if (firstConn == 0L) "ثبت نشده (برای اولین اتصال ذخیره می‌شود)" else java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.US).format(java.util.Date(firstConn))
        container.addView(makeCard("اولین اتصال ثبت‌شده", firstStr))

        // Limitations
        container.addView(makeCard("محدودیت‌های شفاف",
            "• فقط فیلدهایی که با موفقیت خوانده شده‌اند نمایش داده می‌شوند — سایر موارد «نامشخص» هستند.\n• دمای تیغه توسط پروتکل ارائه نمی‌شود.\n• پروفایل گرمایش/محدودیت ایمنی قابل تغییر نیست.\n• آپدیت فریم‌ور فقط با اپ رسمی."))

        val btnBack = makeButton("بازگشت")
        btnBack.setOnClickListener { finish() }
        container.addView(btnBack)

        setContentView(root)
        supportActionBar?.title = "گذرنامه"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }

    private fun header(title: String, subtitle: String) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(6), dp(8), dp(6), dp(12))
        addView(TextView(context).apply { text = title; textSize = 20f; setTypeface(typeface, android.graphics.Typeface.BOLD); setTextColor(ContextCompat.getColor(context, R.color.text_primary)) })
        addView(TextView(context).apply { text = subtitle; textSize = 13f; setTextColor(ContextCompat.getColor(context, R.color.iqos_electric_blue_light)); setPadding(0, dp(4), 0, 0) })
    }
    private fun sectionTitle(t: String) = TextView(this).apply {
        text = t; textSize = 14f; setTypeface(typeface, android.graphics.Typeface.BOLD)
        setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
        setPadding(0, dp(14), 0, dp(8))
    }
    private fun infoCard(s: DeviceSnapshot) = makeCard("مشخصات", buildString {
        fun f(v: String?) = if (v.isNullOrBlank()) "نامشخص (هنوز خوانده نشده)" else v
        append("نام محصول: ${s.model.displayName}\n")
        append("سازنده: ${f(s.manufacturer)}\n")
        append("شماره مدل (GATT): ${f(s.modelNumber)}\n")
        append("شماره سریال: ${f(s.serialNumber)}\n")
        append("نسخه سخت‌افزار: ${f(s.hardwareRevision)}\n")
        append("نسخه فریم‌ور (GATT): ${f(s.firmwareRevision)}\n")
        append("نسخه نرم‌افزار (GATT): ${f(s.softwareRevision)}\n")
        append("فریم‌ور بدنه (Stick): ${f(s.stickFirmware)}\n")
        append("فریم‌ور هولدر: ${f(s.holderFirmware)}\n")
        append("شماره محصول بدنه: ${f(s.stickProductNumber)}\n")
        append("شماره محصول هولدر: ${f(s.holderProductNumber)}\n")
        append("فریم‌ور کلی: ${s.stickFirmware ?: s.firmwareRevision ?: s.softwareRevision ?: "نامشخص"}\n")
        append("مدل شناسایی‌شده: ${s.model.displayName}\n")
        append("قابلیت هولدر: ${if (s.model.supportsChargeStartVibration()) "دارد" else "نامشخص/ندارد"}\n")
        append("\nپشتیبانی قابلیت‌ها:\n")
        s.capabilityRows().forEach { (k, v) -> append("• $k: $v\n") }
    })

    private fun capabilityCard(s: DeviceSnapshot): LinearLayout {
        val rows = s.capabilityRows()
        return makeCard("قابلیت‌های این مدل (مستند)", rows.joinToString("\n") { (k, v) -> "• $k: $v" })
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun makeCard(title: String, body: String) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setBackgroundResource(R.drawable.shape_card_stat)
        setPadding(dp(16), dp(14), dp(16), dp(14))
        val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        lp.topMargin = dp(10); layoutParams = lp
        addView(TextView(context).apply { text = title; textSize = 13f; setTypeface(typeface, android.graphics.Typeface.BOLD); setTextColor(ContextCompat.getColor(context, R.color.text_primary)) })
        addView(TextView(context).apply { text = body; textSize = 11f; setTextColor(ContextCompat.getColor(context, R.color.text_secondary)); setPadding(0, dp(6), 0, 0) })
    }
    private fun makeButton(label: String) = androidx.appcompat.widget.AppCompatButton(this).apply {
        text = label; textSize = 12f
        val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(48)); lp.topMargin = dp(16); layoutParams = lp
        setBackgroundResource(R.drawable.shape_button_outline)
        setTextColor(ContextCompat.getColor(context, R.color.text_primary))
    }
}
