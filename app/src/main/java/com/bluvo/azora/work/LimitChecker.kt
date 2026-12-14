package com.bluvo.azora.work

import android.content.Context
import com.bluvo.azora.AppConfig
import com.bluvo.azora.R
import com.bluvo.azora.data.Prefs
import com.bluvo.azora.data.UsageRepository
import com.bluvo.azora.data.UsageSnapshot
import com.bluvo.azora.data.findHeavyApp
import com.bluvo.azora.util.formatBytes
import com.bluvo.azora.util.todayKey

/**
 * Checks today's usage against the daily limit and sends each alert level (50/80/90/100)
 * at most once per day. The counter "resets" automatically: usage is always computed from
 * local midnight, and the alert state is cleared when the date changes.
 */
class LimitChecker(context: Context) {
    private val ctx = context.applicationContext
    private val prefs = Prefs(ctx)
    private val repo = UsageRepository(ctx)

    fun run(snapshot: UsageSnapshot? = null) {
        val snap = snapshot ?: repo.load(full = false)
        if (!snap.hasUsageAccess) return

        val today = todayKey()
        if (prefs.notifyDay != today) {
            prefs.notifyDay = today
            prefs.notifyLevel = 0
            prefs.heavyAlerted = emptySet()
        }
        prefs.saveDay(today, snap.totals.today)

        if (!prefs.alertsEnabled) return

        val limit = prefs.limitBytes
        if (limit > 0) {
            val used = if (prefs.includeWifi) snap.totals.today.total else snap.totals.today.mobile
            val pct = (used * 100 / limit).toInt()
            val level = AppConfig.LIMIT_LEVELS.lastOrNull { pct >= it } ?: 0
            if (level > prefs.notifyLevel) {
                prefs.notifyLevel = level
                if (level >= 100) {
                    Notifier.send(
                        ctx, 1000 + level,
                        ctx.getString(R.string.notif_limit_over_title),
                        ctx.getString(R.string.notif_limit_over_text, formatBytes(used), formatBytes(limit))
                    )
                } else {
                    Notifier.send(
                        ctx, 1000 + level,
                        ctx.getString(R.string.notif_limit_title, level),
                        ctx.getString(R.string.notif_limit_text, formatBytes(used), formatBytes(limit))
                    )
                }
            }
        }

        if (prefs.heavyAlerts) {
            val heavy = findHeavyApp(snap.apps, snap.totals.today.mobile)
            if (heavy != null && heavy.packageName !in prefs.heavyAlerted) {
                prefs.heavyAlerted = prefs.heavyAlerted + heavy.packageName
                Notifier.send(
                    ctx, 2000 + (heavy.packageName.hashCode() and 0xFFF),
                    ctx.getString(R.string.notif_heavy_title),
                    ctx.getString(R.string.notif_heavy_text, heavy.label, formatBytes(heavy.today.mobile))
                )
            }
        }
    }
}
