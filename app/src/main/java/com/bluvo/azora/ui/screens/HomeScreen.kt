package com.bluvo.azora.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.DataUsage
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.bluvo.azora.AppConfig
import com.bluvo.azora.BuildConfig
import com.bluvo.azora.MainViewModel
import com.bluvo.azora.R
import com.bluvo.azora.data.Traffic
import com.bluvo.azora.data.findHeavyApp
import com.bluvo.azora.ui.components.AnimatedCounter
import com.bluvo.azora.ui.components.AzoraLogo
import com.bluvo.azora.ui.components.GlassButton
import com.bluvo.azora.ui.components.GlassCard
import com.bluvo.azora.ui.components.IconBadge
import com.bluvo.azora.ui.components.LegendDot
import com.bluvo.azora.ui.components.PermissionCard
import com.bluvo.azora.ui.components.ProgressRing
import com.bluvo.azora.ui.components.RightsFooter
import com.bluvo.azora.ui.components.RoundIconButton
import com.bluvo.azora.ui.components.SectionTitle
import com.bluvo.azora.ui.components.UsageBarChart
import com.bluvo.azora.ui.components.appear
import com.bluvo.azora.ui.theme.Azora
import com.bluvo.azora.util.formatBytes

fun openUsageAccessSettings(ctx: android.content.Context) {
    try {
        ctx.startActivity(
            Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS, Uri.parse("package:${ctx.packageName}"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    } catch (_: Exception) {
        try {
            ctx.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {}
    }
}

@Composable
fun HomeScreen(vm: MainViewModel) {
    val c = Azora.colors
    val ctx = LocalContext.current
    val usage = vm.usage
    val battery = vm.battery
    var showInfo by remember { mutableStateOf(false) }

    val limit = vm.limitBytes
    val today = usage?.totals?.today ?: Traffic()
    val usedForLimit = if (vm.includeWifi) today.total else today.mobile
    val percent = if (limit > 0) usedForLimit.toFloat() / limit else 0f
    val heavy = if (usage != null && usage.hasUsageAccess) findHeavyApp(usage.apps, usage.totals.today.mobile) else null
    val withData = usage?.apps?.count { it.today.total > 0 } ?: 0
    val inUse = usage?.apps?.count { it.foregroundTodayMs > 0 } ?: 0

    LazyColumn(
        Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth().appear(0), verticalAlignment = Alignment.CenterVertically) {
                AzoraLogo(Modifier.size(46.dp))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(AppConfig.APP_NAME, color = c.text, fontSize = 22.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                    Text(stringResource(R.string.home_subtitle), color = c.textDim, fontSize = 13.sp)
                }
                RoundIconButton(Icons.Rounded.Info, stringResource(R.string.cd_info), { showInfo = true })
                Spacer(Modifier.width(10.dp))
                RoundIconButton(Icons.Rounded.Refresh, stringResource(R.string.cd_refresh), { vm.refresh() }, rotating = vm.loading)
            }
        }

        if (usage != null && !usage.hasUsageAccess) {
            item { PermissionCard({ openUsageAccessSettings(ctx) }, Modifier.appear(1)) }
        }

        if (heavy != null) {
            item {
                val share = (heavy.today.mobile * 100 / usage!!.totals.today.mobile.coerceAtLeast(1L)).toInt()
                GlassCard(Modifier.fillMaxWidth().appear(1)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(Icons.Rounded.Warning, c.warn)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(R.string.alert_heavy_title), color = c.warn, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                stringResource(R.string.alert_heavy_text, heavy.label, formatBytes(heavy.today.mobile), share),
                                color = c.text, fontSize = 13.sp, lineHeight = 19.sp
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(Modifier.fillMaxWidth().appear(1), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                StatTile(Modifier.weight(1f), Icons.Rounded.DataUsage, stringResource(R.string.home_data_today)) {
                    AnimatedCounter(today.total.toFloat(), fontSize = 22.sp) { formatBytes(it.toLong()) }
                }
                StatTile(Modifier.weight(1f), Icons.Rounded.BatteryChargingFull, stringResource(R.string.home_battery)) {
                    AnimatedCounter(battery.level.toFloat(), fontSize = 22.sp) { "${it.toInt()}%" }
                }
            }
        }

        item {
            GlassCard(Modifier.fillMaxWidth().appear(2)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val ringColor = when {
                        limit <= 0 -> c.accent
                        percent >= 1f -> c.danger
                        percent >= 0.8f -> c.warn
                        else -> c.accent
                    }
                    ProgressRing(progress = percent, diameter = 128.dp, stroke = 12.dp, color = ringColor) {
                        if (limit > 0) AnimatedCounter(percent * 100f, fontSize = 26.sp) { "${it.toInt()}%" }
                        else Text("—", color = c.textDim, fontSize = 26.sp)
                    }
                    Spacer(Modifier.width(18.dp))
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.home_daily_limit), color = c.textDim, fontSize = 13.sp)
                        Text(
                            if (limit > 0) formatBytes(limit) else stringResource(R.string.home_no_limit),
                            color = c.text, fontSize = 22.sp, fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(stringResource(R.string.home_used, formatBytes(usedForLimit)), color = c.text, fontSize = 14.sp)
                        Text(
                            stringResource(if (vm.includeWifi) R.string.home_scope_both else R.string.home_scope_mobile),
                            color = c.textDim, fontSize = 12.sp
                        )
                        if (limit > 0) {
                            Spacer(Modifier.height(8.dp))
                            val (label, col) = when {
                                percent >= 1f -> R.string.home_status_over to c.danger
                                percent >= 0.8f -> R.string.home_status_warn to c.warn
                                else -> R.string.home_status_ok to c.ok
                            }
                            Text(stringResource(label), color = col, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        item {
            GlassCard(Modifier.fillMaxWidth().appear(3)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        AnimatedCounter(withData.toFloat(), fontSize = 30.sp, color = c.accent) { "${it.toInt()}" }
                        Text(stringResource(R.string.home_apps_with_data), color = c.textDim, fontSize = 12.sp)
                    }
                    Box(Modifier.width(1.dp).height(48.dp).background(c.track))
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        AnimatedCounter(inUse.toFloat(), fontSize = 30.sp, color = c.accent) { "${it.toInt()}" }
                        Text(stringResource(R.string.home_apps_in_use), color = c.textDim, fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(stringResource(R.string.home_apps_note), color = c.textDim, fontSize = 11.sp, modifier = Modifier.fillMaxWidth())
            }
        }

        item {
            GlassCard(Modifier.fillMaxWidth().appear(4)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    SectionTitle(stringResource(R.string.home_chart_title), Modifier.weight(1f))
                    LegendDot(c.accent, stringResource(R.string.legend_mobile))
                    Spacer(Modifier.width(12.dp))
                    LegendDot(c.accent2, stringResource(R.string.legend_wifi))
                }
                Spacer(Modifier.height(14.dp))
                UsageBarChart(usage?.history ?: emptyList(), Modifier.fillMaxWidth())
            }
        }

        item { RightsFooter(Modifier.fillMaxWidth().padding(top = 8.dp)) }
    }

    if (showInfo) AppInfoDialog { showInfo = false }
}

@Composable
private fun StatTile(modifier: Modifier, icon: ImageVector, label: String, value: @Composable () -> Unit) {
    GlassCard(modifier) {
        IconBadge(icon)
        Spacer(Modifier.height(12.dp))
        Text(label, color = Azora.colors.textDim, fontSize = 13.sp)
        Spacer(Modifier.height(2.dp))
        value()
    }
}

@Composable
fun AppInfoDialog(onDismiss: () -> Unit) {
    val c = Azora.colors
    Dialog(onDismissRequest = onDismiss) {
        Box(
            Modifier.clip(RoundedCornerShape(30.dp))
                .background(Brush.verticalGradient(listOf(c.bgTop, c.bgMid, c.bgBottom)))
        ) {
            Column(Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                AzoraLogo(Modifier.size(84.dp))
                Spacer(Modifier.height(10.dp))
                Text(stringResource(R.string.info_title), color = c.textDim, fontSize = 12.sp)
                Text(AppConfig.APP_NAME, color = c.text, fontSize = 24.sp, fontWeight = FontWeight.Bold, letterSpacing = 6.sp)
                Text(stringResource(R.string.about_version, BuildConfig.VERSION_NAME), color = c.textDim, fontSize = 12.sp)
                Spacer(Modifier.height(12.dp))
                Text(stringResource(R.string.about_desc), color = c.text, fontSize = 13.sp, lineHeight = 20.sp)
                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = c.track)
                Spacer(Modifier.height(12.dp))
                RightsFooter()
                Spacer(Modifier.height(16.dp))
                GlassButton(stringResource(R.string.close), onDismiss)
            }
        }
    }
}
