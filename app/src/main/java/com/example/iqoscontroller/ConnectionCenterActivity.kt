package com.example.iqoscontroller

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.pm.PackageManager
import android.os.Build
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
 * Connection center — improved BLE management UI.
 */
class ConnectionCenterActivity : AppCompatActivity() {

    private lateinit var cm: IqosConnectionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cm = IqosConnectionManager.getInstance(this)

        val root = ScrollView(this).apply { setBackgroundColor(ContextCompat.getColor(this@ConnectionCenterActivity, R.color.iqos_dark_bg)) }
        val container = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(16), dp(16), dp(24)) }
        root.addView(container)

        container.addView(header("مرکز اتصال", "مدیریت BLE — وضعیت زنده، قدرت سیگنال و پایداری"))

        val snap = cm.snapshot

        // Status card with prominent visualization
        val statusCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundResource(R.drawable.shape_card_stat)
            setPadding(dp(16), dp(16), dp(16), dp(16))
            val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT); lp.topMargin = dp(8); layoutParams = lp
        }
        val dot = View(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(14), dp(14))
            setBackgroundResource(R.drawable.shape_status_indicator)
            backgroundTintList = android.content.res.ColorStateList.valueOf(
                ContextCompat.getColor(this@ConnectionCenterActivity, if (cm.isConnected()) R.color.status_connected else R.color.status_disconnected)
            )
        }
        val statusRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; addView(dot); addView(TextView(this@ConnectionCenterActivity).apply { text = "  ${snap.state.displayNameFa} — ${snap.transport.displayName}"; textSize = 14f; setTypeface(typeface, android.graphics.Typeface.BOLD); setTextColor(ContextCompat.getColor(this@ConnectionCenterActivity, R.color.text_primary)) }) }
        statusCard.addView(statusRow)
        statusCard.addView(TextView(this).apply { text = "آدرس: ${snap.address ?: "—"} | مدل: ${snap.model.displayName}"; textSize = 11f; setTextColor(ContextCompat.getColor(this@ConnectionCenterActivity, R.color.text_secondary)); setPadding(0, dp(8), 0, 0) })
        statusCard.addView(TextView(this).apply { text = "قدرت سیگنال: ${snap.signalQualityFa() ?: "نامشخص"} (RSSI: ${snap.rssi?.let { "$it dBm" } ?: "—"})"; textSize = 11f; setTextColor(ContextCompat.getColor(this@ConnectionCenterActivity, R.color.text_muted)); setPadding(0, dp(4), 0, 0) })
        statusCard.addView(signalBar(snap.rssi))
        statusCard.addView(TextView(this).apply { text = "پایداری: ${stabilityText(snap)}"; textSize = 11f; setTextColor(ContextCompat.getColor(this@ConnectionCenterActivity, R.color.text_secondary)); setPadding(0, dp(8), 0, 0) })
        statusCard.addView(TextView(this).apply {
            val last = getSharedPreferences("iqos_app_settings", MODE_PRIVATE).getLong("last_sync_time", 0L)
            text = "آخرین اتصال: ${if (last==0L) "—" else SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(last)) }"
            textSize = 11f; setTextColor(ContextCompat.getColor(this@ConnectionCenterActivity, R.color.text_muted)); setPadding(0, dp(4), 0, 0)
        })
        container.addView(statusCard)

        // Controls
        val btnScan = makeButton(if (cm.isConnected()) "قطع اتصال" else "جستجو و اتصال")
        btnScan.setOnClickListener {
            if (cm.isConnected()) { cm.disconnect(); Toast.makeText(this, "قطع شد", Toast.LENGTH_SHORT).show(); recreate() }
            else { finish(); Toast.makeText(this, "به خانه برگردید و اتصال را شروع کنید", Toast.LENGTH_LONG).show() }
        }
        container.addView(btnScan)

        val btnRssi = makeButton("بروزرسانی قدرت سیگنال", outline = true)
        btnRssi.setOnClickListener {
            if (cm.isConnected()) { cm.requestSignalStrength(); Toast.makeText(this, "درخواست RSSI ارسال شد", Toast.LENGTH_SHORT).show() }
            else Toast.makeText(this, "دستگاه متصل نیست", Toast.LENGTH_SHORT).show()
        }
        container.addView(btnRssi)

        // Permissions status
        container.addView(makeCard("مجوزهای بلوتوث", permissionStatus()))

        // Troubleshooting
        container.addView(makeCard("عیب‌یابی اتصال",
            "• اگر اتصال مکرر قطع می‌شود، حالت بهینه‌سازی باتری را غیرفعال کنید.\n• مطمئن شوید دستگاه در محدوده 10 متر است.\n• بلوتوث را یک‌بار خاموش/روشن کنید.\n• در Android 12+ مجوزهای «دستگاه‌های نزدیک» را بررسی کنید.\n• اگر قبلاً جفت شده‌اید، اسکن ممکن است دستگاه بدون-تبلیغ را پیدا نکند — از «اتصال به دستگاه قبلی» استفاده کنید."))

        // Lifecycle note
        container.addView(makeCard("مدیریت چرخه حیات",
            "اپ هنگام رفتن به پس‌زمینه اتصال را حفظ می‌کند (در صورت فعال بودن همگام‌سازی پس‌زمینه). سوئیچ بین برنامه‌ها باعث قطع ناخواسته نمی‌شود."))

        container.addView(makeButton("بازگشت", outline = true).apply { setOnClickListener { finish() } })

        setContentView(root)
        supportActionBar?.title = "اتصال"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // Listen for snapshot updates to refresh
        cm.addListener(object : IqosConnectionManager.Listener {
            override fun onSnapshotUpdated(snapshot: DeviceSnapshot) { runOnUiThread { recreate() } }
        })
    }

    private fun signalBar(rssi: Int?): View {
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(12)); lp.topMargin = dp(8); layoutParams = lp
        }
        val level = when { rssi == null -> 0; rssi >= -55 -> 4; rssi >= -67 -> 3; rssi >= -80 -> 2; rssi >= -90 -> 1; else -> 1 }
        for (i in 1..4) {
            val v = View(this).apply {
                val lp2 = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f); lp2.marginEnd = dp(4); layoutParams = lp2
                setBackgroundColor(ContextCompat.getColor(this@ConnectionCenterActivity, if (i <= level) R.color.iqos_electric_blue else R.color.divider_color))
            }
            bar.addView(v)
        }
        return bar
    }

    private fun stabilityText(s: DeviceSnapshot): String = when {
        s.rssi == null -> "نامشخص (هنوز RSSI خوانده نشده)"
        s.rssi!! >= -67 -> "عالی — اتصال پایدار"
        s.rssi!! >= -80 -> "خوب — کمی نوسان ممکن است"
        s.rssi!! >= -90 -> "ضعیف — احتمال قطع"
        else -> "بسیار ضعیف — دستگاه را نزدیک‌تر کنید"
    }

    private fun permissionStatus(): String {
        val sb = StringBuilder()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val scan = checkSelfPermission(Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED
            val conn = checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED
            sb.append("Android ${Build.VERSION.SDK_INT}: BLUETOOTH_SCAN=${if (scan) "مجاز" else "غیرمجاز"}, BLUETOOTH_CONNECT=${if (conn) "مجاز" else "غیرمجاز"}\n")
            if (!scan || !conn) sb.append("مجوزها را از تنظیمات برنامه اعطا کنید.")
            else sb.append("مجوزها کامل هستند.")
        } else {
            val fine = checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
            sb.append("Android ${Build.VERSION.SDK_INT}: ACCESS_FINE_LOCATION=${if (fine) "مجاز" else "غیرمجاز"} — برای BLE در این نسخه لازم است.")
        }
        val bt = (getSystemService(BLUETOOTH_SERVICE) as BluetoothManager).adapter
        sb.append("\nبلوتوث سیستم: ${if (bt?.isEnabled == true) "روشن" else "خاموش"}")
        return sb.toString()
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun header(t: String, s: String) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL; setPadding(dp(4), dp(8), dp(4), dp(10))
        addView(TextView(this@ConnectionCenterActivity).apply { text = t; textSize = 18f; setTypeface(typeface, android.graphics.Typeface.BOLD); setTextColor(ContextCompat.getColor(this@ConnectionCenterActivity, R.color.text_primary)) })
        addView(TextView(this@ConnectionCenterActivity).apply { text = s; textSize = 11f; setTextColor(ContextCompat.getColor(this@ConnectionCenterActivity, R.color.text_muted)); setPadding(0, dp(4), 0, 0) })
    }
    private fun makeCard(title: String, body: String) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL; setBackgroundResource(R.drawable.shape_card_stat); setPadding(dp(16), dp(14), dp(16), dp(14))
        val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT); lp.topMargin = dp(10); layoutParams = lp
        addView(TextView(this@ConnectionCenterActivity).apply { text = title; textSize = 13f; setTypeface(typeface, android.graphics.Typeface.BOLD); setTextColor(ContextCompat.getColor(this@ConnectionCenterActivity, R.color.text_primary)) })
        addView(TextView(this@ConnectionCenterActivity).apply { text = body; textSize = 11f; setTextColor(ContextCompat.getColor(this@ConnectionCenterActivity, R.color.text_secondary)); setPadding(0, dp(6), 0, 0) })
    }
    private fun makeButton(label: String, outline: Boolean = false) = androidx.appcompat.widget.AppCompatButton(this).apply {
        text = label; textSize = 12f
        val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(48)); lp.topMargin = dp(12); layoutParams = lp
        if (outline) { setBackgroundResource(R.drawable.shape_button_outline); setTextColor(ContextCompat.getColor(this@ConnectionCenterActivity, R.color.text_primary)) }
        else { setBackgroundResource(R.drawable.shape_button_solid_teal); setTextColor(ContextCompat.getColor(this@ConnectionCenterActivity, R.color.iqos_dark_bg)) }
    }
}
