package com.example.iqoscontroller

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Home screen widget showing last known connection state, battery, last sync time.
 * Clearly indicates staleness. Does NOT pretend to have live BLE when Android restricts background.
 */
class IqosWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        fun updateAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(android.content.ComponentName(context, IqosWidgetProvider::class.java))
            for (id in ids) updateWidget(context, manager, id)
        }

        private fun updateWidget(context: Context, manager: AppWidgetManager, widgetId: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_iqos)

            val prefs = context.getSharedPreferences("iqos_app_settings", Context.MODE_PRIVATE)
            val battPrefs = context.getSharedPreferences("iqos_battery_history", Context.MODE_PRIVATE)
            val devicePrefs = context.getSharedPreferences("iqos_devices", Context.MODE_PRIVATE)

            // Last known state via snapshot singleton
            var snapshotText: String
            var batteryText: String
            var syncText: String
            var isStale: Boolean

            try {
                val cm = IqosConnectionManager.getInstance(context)
                val snap = cm.snapshot
                val isConnected = cm.isConnected()
                snapshotText = if (isConnected) "متصل — ${snap.model.displayName}" else "قطع — آخرین: ${snap.state.displayNameFa}"
                batteryText = snap.displayPercent()?.let { "$it%" } ?: (snap.batteryVolts()?.let { "%.2fV".format(it) } ?: "—")
                isStale = !isConnected
            } catch (_: Exception) {
                snapshotText = "اطلاعات موجود نیست"
                batteryText = "—"
                isStale = true
            }

            val lastSync = prefs.getLong("last_sync_time", 0L)
            syncText = if (lastSync == 0L) "همگام‌سازی: هرگز"
            else {
                val ageMin = (System.currentTimeMillis() - lastSync) / 60000
                val fmt = SimpleDateFormat("HH:mm dd/MM", Locale.US).format(Date(lastSync))
                if (ageMin > 60) "همگام‌سازی: $fmt (قدیمی)" else "همگام‌سازی: $fmt"
            }

            views.setTextViewText(R.id.widgetStatus, snapshotText)
            views.setTextViewText(R.id.widgetBattery, "باتری: $batteryText")
            views.setTextViewText(R.id.widgetSync, syncText)
            if (isStale) views.setTextViewText(R.id.widgetStale, "⚠ داده ممکن است قدیمی باشد — اپ را باز کنید")
            else views.setTextViewText(R.id.widgetStale, "● زنده")

            // Launch app on click
            val intent = Intent(context, MainActivity::class.java)
            val pending = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            views.setOnClickPendingIntent(R.id.widgetRoot, pending)

            manager.updateAppWidget(widgetId, views)
        }
    }
}
