package com.bluvo.azora.data

import com.bluvo.azora.AppConfig
import java.time.LocalDate

data class Traffic(val mobile: Long = 0L, val wifi: Long = 0L) {
    val total: Long get() = mobile + wifi
}

data class InstalledApp(val packageName: String, val label: String, val uid: Int)

data class AppUsage(
    val packageName: String,
    val label: String,
    val today: Traffic,
    val week: Traffic,
    val month: Traffic,
    val foregroundTodayMs: Long,
)

data class DeviceTotals(
    val today: Traffic = Traffic(),
    val week: Traffic = Traffic(),
    val month: Traffic = Traffic(),
)

data class DayPoint(val date: LocalDate, val traffic: Traffic)

data class UsageSnapshot(
    val hasUsageAccess: Boolean,
    val apps: List<AppUsage>,
    val totals: DeviceTotals,
    val history: List<DayPoint>,
    /** Today's device traffic that cannot be attributed to a listed launchable app. */
    val otherToday: Long,
    val updatedAt: Long,
)

data class BatteryState(
    val level: Int,
    val status: Int,
    val plugged: Int,
    val health: Int,
    val temperatureC: Float?,
    val voltageMv: Int?,
    val technology: String?,
    val currentMa: Int?,
    val powerSave: Boolean,
)

fun findHeavyApp(apps: List<AppUsage>, totalMobileToday: Long): AppUsage? {
    if (totalMobileToday <= 0L) return null
    return apps
        .filter {
            it.today.mobile >= AppConfig.HEAVY_APP_MIN_BYTES &&
                it.today.mobile.toDouble() / totalMobileToday >= AppConfig.HEAVY_APP_SHARE
        }
        .maxByOrNull { it.today.mobile }
}
