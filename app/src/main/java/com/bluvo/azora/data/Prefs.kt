package com.bluvo.azora.data

import android.content.Context
import com.bluvo.azora.AppConfig
import java.time.LocalDate

/** Local-only storage (SharedPreferences, private to the app). */
class Prefs(context: Context) {
    private val sp = context.applicationContext.getSharedPreferences("azora_prefs", Context.MODE_PRIVATE)

    var limitBytes: Long
        get() = sp.getLong("limit_bytes", AppConfig.DEFAULT_LIMIT_BYTES)
        set(v) { sp.edit().putLong("limit_bytes", v).apply() }

    var includeWifi: Boolean
        get() = sp.getBoolean("include_wifi", false)
        set(v) { sp.edit().putBoolean("include_wifi", v).apply() }

    var alertsEnabled: Boolean
        get() = sp.getBoolean("alerts_enabled", true)
        set(v) { sp.edit().putBoolean("alerts_enabled", v).apply() }

    var heavyAlerts: Boolean
        get() = sp.getBoolean("heavy_alerts", true)
        set(v) { sp.edit().putBoolean("heavy_alerts", v).apply() }

    /** 0 = system, 1 = light, 2 = dark */
    var themeMode: Int
        get() = sp.getInt("theme_mode", 0)
        set(v) { sp.edit().putInt("theme_mode", v).apply() }

    var notifyDay: String
        get() = sp.getString("notify_day", "") ?: ""
        set(v) { sp.edit().putString("notify_day", v).apply() }

    var notifyLevel: Int
        get() = sp.getInt("notify_level", 0)
        set(v) { sp.edit().putInt("notify_level", v).apply() }

    var heavyAlerted: Set<String>
        get() = sp.getStringSet("heavy_alerted", emptySet()) ?: emptySet()
        set(v) { sp.edit().putStringSet("heavy_alerted", v.toSet()).apply() }

    /** Saves the day's device traffic ("mobile,wifi") and prunes entries older than 40 days. */
    fun saveDay(date: String, t: Traffic) {
        val limitDate = LocalDate.now().minusDays(40).toString()
        val editor = sp.edit()
        sp.all.keys.filter { it.startsWith("day_") && it.removePrefix("day_") < limitDate }
            .forEach { editor.remove(it) }
        editor.putString("day_$date", "${t.mobile},${t.wifi}").apply()
    }
}
