package com.bluvo.azora.data

import android.app.AppOpsManager
import android.app.usage.NetworkStats
import android.app.usage.NetworkStatsManager
import android.app.usage.UsageStats
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.BatteryManager
import android.os.PowerManager
import android.os.Process
import com.bluvo.azora.util.startOfDay
import java.time.LocalDate
import kotlin.math.abs
import kotlin.math.max

/** Reads everything from official Android APIs only. Nothing is invented or sent anywhere. */
class UsageRepository(context: Context) {
    private val context = context.applicationContext
    private val pm = this.context.packageManager
    private val nsm = this.context.getSystemService(Context.NETWORK_STATS_SERVICE) as NetworkStatsManager
    private val usm = this.context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager

    fun hasUsageAccess(): Boolean {
        val ops = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = ops.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    @Suppress("DEPRECATION")
    fun installedApps(): List<InstalledApp> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return pm.queryIntentActivities(intent, 0)
            .map { it.activityInfo.applicationInfo }
            .distinctBy { it.packageName }
            .map { InstalledApp(it.packageName, pm.getApplicationLabel(it).toString(), it.uid) }
            .sortedBy { it.label.lowercase() }
    }

    private fun uidBytes(type: Int, start: Long, end: Long): Map<Int, Long> {
        val out = HashMap<Int, Long>()
        var stats: NetworkStats? = null
        try {
            stats = nsm.querySummary(type, null, start, end)
            val bucket = NetworkStats.Bucket()
            while (stats.hasNextBucket()) {
                stats.getNextBucket(bucket)
                out[bucket.uid] = (out[bucket.uid] ?: 0L) + bucket.rxBytes + bucket.txBytes
            }
        } catch (_: Exception) {
            // Stats unavailable for this range: leave empty rather than inventing numbers.
        } finally {
            try { stats?.close() } catch (_: Exception) {}
        }
        return out
    }

    private fun deviceBytes(type: Int, start: Long, end: Long): Long = try {
        val b = nsm.querySummaryForDevice(type, null, start, end)
        b.rxBytes + b.txBytes
    } catch (_: Exception) {
        0L
    }

    @Suppress("DEPRECATION")
    private fun deviceTraffic(start: Long, end: Long) = Traffic(
        mobile = deviceBytes(ConnectivityManager.TYPE_MOBILE, start, end),
        wifi = deviceBytes(ConnectivityManager.TYPE_WIFI, start, end),
    )

    /** full = today + week + month + 7-day history. Background checks use full = false (lighter). */
    @Suppress("DEPRECATION")
    fun load(full: Boolean = true): UsageSnapshot {
        val now = System.currentTimeMillis()
        val installed = installedApps()
        if (!hasUsageAccess()) {
            val apps = installed.map {
                AppUsage(it.packageName, it.label, Traffic(), Traffic(), Traffic(), 0L)
            }
            return UsageSnapshot(false, apps, DeviceTotals(), emptyList(), 0L, now)
        }

        val starts = if (full) listOf(startOfDay(0), startOfDay(6), startOfDay(29)) else listOf(startOfDay(0))
        val mobile = starts.map { uidBytes(ConnectivityManager.TYPE_MOBILE, it, now) }
        val wifi = starts.map { uidBytes(ConnectivityManager.TYPE_WIFI, it, now) }
        val foreground: Map<String, UsageStats> = try {
            usm.queryAndAggregateUsageStats(startOfDay(0), now)
        } catch (_: Exception) {
            emptyMap()
        }

        fun traffic(i: Int, uid: Int) =
            Traffic(mobile.getOrNull(i)?.get(uid) ?: 0L, wifi.getOrNull(i)?.get(uid) ?: 0L)

        val apps = installed.map { a ->
            AppUsage(
                packageName = a.packageName,
                label = a.label,
                today = traffic(0, a.uid),
                week = traffic(1, a.uid),
                month = traffic(2, a.uid),
                foregroundTodayMs = foreground[a.packageName]?.totalTimeInForeground ?: 0L,
            )
        }

        val totals = DeviceTotals(
            today = deviceTraffic(starts[0], now),
            week = if (full) deviceTraffic(starts[1], now) else Traffic(),
            month = if (full) deviceTraffic(starts[2], now) else Traffic(),
        )
        val history = if (full) {
            (6 downTo 0).map { d ->
                val s = startOfDay(d)
                val e = if (d == 0) now else startOfDay(d - 1)
                DayPoint(LocalDate.now().minusDays(d.toLong()), deviceTraffic(s, e))
            }
        } else emptyList()

        val attributed = apps.sumOf { it.today.total }
        val other = max(0L, totals.today.total - attributed)
        return UsageSnapshot(true, apps, totals, history, other, now)
    }

    fun readBattery(): BatteryState {
        val i = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = i?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = i?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val pct = if (level >= 0 && scale > 0) level * 100 / scale else 0

        val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val raw = try {
            bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
        } catch (_: Exception) {
            Int.MIN_VALUE
        }
        // Most devices report microamps, some report milliamps.
        val ma = if (raw == Int.MIN_VALUE || raw == 0) null else {
            val a = abs(raw)
            if (a >= 20_000) a / 1000 else a
        }
        val temp = i?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE)
            ?.takeIf { it != Int.MIN_VALUE }?.let { it / 10f }
        val volt = i?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0)?.takeIf { it > 0 }
        val power = context.getSystemService(Context.POWER_SERVICE) as PowerManager

        return BatteryState(
            level = pct,
            status = i?.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN)
                ?: BatteryManager.BATTERY_STATUS_UNKNOWN,
            plugged = i?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0,
            health = i?.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_UNKNOWN)
                ?: BatteryManager.BATTERY_HEALTH_UNKNOWN,
            temperatureC = temp,
            voltageMv = volt,
            technology = i?.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY)?.takeIf { it.isNotBlank() },
            currentMa = ma,
            powerSave = power.isPowerSaveMode,
        )
    }
}
