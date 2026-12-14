package com.bluvo.azora.ui.screens

import android.content.Intent
import android.os.BatteryManager
import android.provider.Settings
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bluvo.azora.MainViewModel
import com.bluvo.azora.R
import com.bluvo.azora.ui.components.AnimatedBar
import com.bluvo.azora.ui.components.AnimatedCounter
import com.bluvo.azora.ui.components.AppIcon
import com.bluvo.azora.ui.components.GlassButton
import com.bluvo.azora.ui.components.GlassCard
import com.bluvo.azora.ui.components.IconBadge
import com.bluvo.azora.ui.components.PermissionCard
import com.bluvo.azora.ui.components.ProgressRing
import com.bluvo.azora.ui.components.SectionTitle
import com.bluvo.azora.ui.components.appear
import com.bluvo.azora.ui.components.durationText
import com.bluvo.azora.ui.theme.Azora
import java.util.Locale
import android.provider.Settings

@StringRes
private fun statusRes(s: Int) = when (s) {
    BatteryManager.BATTERY_STATUS_CHARGING -> R.string.bat_charging
    BatteryManager.BATTERY_STATUS_FULL -> R.string.bat_full
    BatteryManager.BATTERY_STATUS_DISCHARGING -> R.string.bat_discharging
    BatteryManager.BATTERY_STATUS_NOT_CHARGING -> R.string.bat_not_charging
    else -> R.string.bat_unknown
}

@StringRes
private fun plugRes(p: Int): Int? = when {
    p and BatteryManager.BATTERY_PLUGGED_AC != 0 -> R.string.plug_ac
    p and BatteryManager.BATTERY_PLUGGED_USB != 0 -> R.string.plug_usb
    p and BatteryManager.BATTERY_PLUGGED_WIRELESS != 0 -> R.string.plug_wireless
    else -> null
}

@StringRes
private fun healthRes(h: Int) = when (h) {
    BatteryManager.BATTERY_HEALTH_GOOD -> R.string.health_good
    BatteryManager.BATTERY_HEALTH_OVERHEAT -> R.string.health_overheat
    BatteryManager.BATTERY_HEALTH_DEAD -> R.string.health_dead
    BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> R.string.health_overvoltage
    BatteryManager.BATTERY_HEALTH_COLD -> R.string.health_cold
    BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE -> R.string.health_failure
    else -> R.string.health_unknown
}

@Composable
fun BatteryScreen(vm: MainViewModel) {
    val c = Azora.colors
    val ctx = LocalContext.current
    val b = vm.battery
    val usage = vm.usage
    val ringColor = when {
        b.level <= 15 -> c.danger
        b.level <= 30 -> c.warn
        else -> c.ok
    }
    val unavailable = stringResource(R.string.bat_unavailable)
    val topApps = usage?.apps.orEmpty().filter { it.foregroundTodayMs > 0 }
        .sortedByDescending { it.foregroundTodayMs }.take(8)
    val maxFg = topApps.firstOrNull()?.foregroundTodayMs?.coerceAtLeast(1L) ?: 1L
    val tips = listOf(R.string.tip_1, R.string.tip_2, R.string.tip_3, R.string.tip_4, R.string.tip_5, R.string.tip_6, R.string.tip_7)

    LazyColumn(
        Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { Text(stringResource(R.string.bat_title), color = c.text, fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.appear(0)) }

        item {
            GlassCard(Modifier.fillMaxWidth().appear(1)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ProgressRing(b.level / 100f, 140.dp, 14.dp, ringColor) {
                        AnimatedCounter(b.level.toFloat(), fontSize = 32.sp) { "${it.toInt()}%" }
                    }
                    Spacer(Modifier.width(18.dp))
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(statusRes(b.status)), color = c.text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        plugRes(b.plugged)?.let {
                            Spacer(Modifier.height(4.dp))
                            Text(stringResource(it), color = c.textDim, fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        item {
            val cells = listOf(
                Triple(Icons.Rounded.Favorite, stringResource(R.string.bat_health), stringResource(healthRes(b.health))),
                Triple(Icons.Rounded.Thermostat, stringResource(R.string.bat_temp), b.temperatureC?.let { String.format(Locale.US, "%.1f °C", it) } ?: unavailable),
                Triple(Icons.Rounded.Bolt, stringResource(R.string.bat_voltage), b.voltageMv?.let { String.format(Locale.US, "%.2f V", it / 1000f) } ?: unavailable),
                Triple(Icons.Rounded.Speed, stringResource(R.string.bat_current), b.currentMa?.let { "$it mA" } ?: unavailable),
                Triple(Icons.Rounded.Tune, stringResource(R.string.bat_tech), b.technology ?: unavailable),
                Triple(Icons.Rounded.BatteryChargingFull, stringResource(R.string.bat_saver), stringResource(if (b.powerSave) R.string.bat_on else R.string.bat_off)),
            )
            Column(Modifier.appear(2), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                cells.chunked(2).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        row.forEach { (icon, label, value) -> InfoTile(Modifier.weight(1f), icon, label, value) }
                    }
                }
            }
        }

        item {
            GlassCard(Modifier.fillMaxWidth().appear(3)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Rounded.Info, c.warn)
                    Spacer(Modifier.width(12.dp))
                    Text(stringResource(R.string.bat_notice_title), color = c.text, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
                Spacer(Modifier.height(10.dp))
                Text(stringResource(R.string.bat_notice_text), color = c.textDim, fontSize = 13.sp, lineHeight = 20.sp)
                Spacer(Modifier.height(12.dp))
                GlassButton(stringResource(R.string.bat_open_system), {
                    try {
                        ctx.startActivity(Intent(Intent.ACTION_POWER_USAGE_SUMMARY).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    } catch (_: Exception) {}
                })
            }
        }

        if (usage != null && !usage.hasUsageAccess) {
            item { PermissionCard({ openUsageAccessSettings(ctx) }, Modifier.appear(4)) }
        } else {
            item {
                GlassCard(Modifier.fillMaxWidth().appear(4)) {
                    SectionTitle(stringResource(R.string.bat_top_title))
                    Spacer(Modifier.height(12.dp))
                    if (topApps.isEmpty()) {
                        Text(stringResource(R.string.bat_top_empty), color = c.textDim, fontSize = 13.sp)
                    }
                    topApps.forEach { app ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            AppIcon(app.packageName, 36.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(app.label, color = c.text, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                                Spacer(Modifier.height(5.dp))
                                AnimatedBar(app.foregroundTodayMs.toFloat() / maxFg, Modifier.fillMaxWidth(), c.accent2)
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(durationText(app.foregroundTodayMs), color = c.accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            GlassCard(Modifier.fillMaxWidth().appear(5)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Rounded.Lightbulb)
                    Spacer(Modifier.width(12.dp))
                    SectionTitle(stringResource(R.string.bat_tips_title))
                }
                Spacer(Modifier.height(10.dp))
                tips.forEach {
                    Text("•  " + stringResource(it), color = c.text, fontSize = 13.sp, lineHeight = 21.sp, modifier = Modifier.padding(vertical = 2.dp))
                }
            }
        }
    }
}

@Composable
private fun InfoTile(modifier: Modifier, icon: ImageVector, label: String, value: String) {
    val c = Azora.colors
    GlassCard(modifier, corner = 22.dp, contentPadding = 14.dp) {
        IconBadge(icon)
        Spacer(Modifier.height(8.dp))
        Text(label, color = c.textDim, fontSize = 12.sp)
        Text(value, color = c.text, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}
