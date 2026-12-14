package com.bluvo.azora.util

import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

const val MB = 1024L * 1024L
const val GB = 1024L * MB

fun formatBytes(bytes: Long): String {
    val v = bytes.coerceAtLeast(0L)
    val b = v.toDouble()
    return when {
        b < 1024.0 -> String.format(Locale.US, "%d B", v)
        b < 1024.0 * 1024 -> String.format(Locale.US, "%.0f KB", b / 1024)
        b < 1024.0 * 1024 * 1024 -> String.format(Locale.US, "%.1f MB", b / (1024.0 * 1024))
        else -> String.format(Locale.US, "%.2f GB", b / (1024.0 * 1024 * 1024))
    }
}

fun todayKey(): String = LocalDate.now().toString()

fun startOfDay(daysAgo: Int = 0): Long =
    LocalDate.now().minusDays(daysAgo.toLong())
        .atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
