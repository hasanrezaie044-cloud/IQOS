package com.example.iqoscontroller

import android.content.Context
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatDelegate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Centralized settings including theme, accent, dashboard customization, animations, language.
 * Persists across restarts and survives upgrade via SharedPreferences.
 */
class SettingsManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("iqos_app_settings", Context.MODE_PRIVATE)
    private val _animationsEnabled = MutableStateFlow(prefs.getBoolean("animations_enabled", true))
    val animationsEnabledFlow = _animationsEnabled.asStateFlow()
    private val _accentFlow = MutableStateFlow(Accent.values().find { it.value == prefs.getString("accent_color", "blue") } ?: Accent.BLUE)
    val accentFlow = _accentFlow.asStateFlow()

    enum class ThemeMode(val value: String, val labelFa: String) {
        SYSTEM("system", "سیستم"),
        DARK("dark", "تیره"),
        LIGHT("light", "روشن")
    }

    enum class Accent(val value: String, val labelFa: String, val colorHex: String) {
        INDIGO("indigo", "نیلی", "#6366F1"),
        BLUE("blue", "آبی", "#3B82F6"),
        TEAL("teal", "فیروزه‌ای", "#06B6D4"),
        ELECTRIC("electric", "برقی", "#38BDF8")
    }

    var themeMode: ThemeMode
        get() = ThemeMode.values().find { it.value == prefs.getString("theme_mode", "dark") } ?: ThemeMode.DARK
        set(v) { prefs.edit().putString("theme_mode", v.value).apply(); applyTheme() }

    var accent: Accent
        get() = _accentFlow.value
        set(v) {
            prefs.edit().putString("accent_color", v.value).apply()
            _accentFlow.value = v
        }

    var animationsEnabled: Boolean
        get() = _animationsEnabled.value
        set(v) {
            prefs.edit().putBoolean("animations_enabled", v).apply()
            _animationsEnabled.value = v
        }

    var reduceMotion: Boolean
        get() = prefs.getBoolean("reduce_motion", false)
        set(v) { prefs.edit().putBoolean("reduce_motion", v).apply() }

    var dashboardShowBattery: Boolean
        get() = prefs.getBoolean("dash_show_battery", true)
        set(v) { prefs.edit().putBoolean("dash_show_battery", v).apply() }

    var dashboardShowSignal: Boolean
        get() = prefs.getBoolean("dash_show_signal", true)
        set(v) { prefs.edit().putBoolean("dash_show_signal", v).apply() }

    var language: String
        get() = prefs.getString("app_language", "fa") ?: "fa"
        set(v) { prefs.edit().putString("app_language", v).apply() }

    var notificationEnabled: Boolean
        get() = prefs.getBoolean("notif_enabled", true)
        set(v) { prefs.edit().putBoolean("notif_enabled", v).apply() }

    fun applyTheme() {
        when (themeMode) {
            ThemeMode.DARK -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            ThemeMode.LIGHT -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            ThemeMode.SYSTEM -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        }
    }

    fun getAccentColorInt(): Int {
        return android.graphics.Color.parseColor(accent.colorHex)
    }

    fun allPrefsSnapshot(): Map<String, *> = prefs.all
}
