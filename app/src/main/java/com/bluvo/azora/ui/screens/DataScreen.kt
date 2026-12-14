package com.bluvo.azora.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.bluvo.azora.MainViewModel
import com.bluvo.azora.R
import com.bluvo.azora.data.AppUsage
import com.bluvo.azora.data.Traffic
import com.bluvo.azora.ui.components.AnimatedBar
import com.bluvo.azora.ui.components.AnimatedCounter
import com.bluvo.azora.ui.components.AppIcon
import com.bluvo.azora.ui.components.GlassCard
import com.bluvo.azora.ui.components.PermissionCard
import com.bluvo.azora.ui.components.appear
import com.bluvo.azora.ui.theme.Azora
import com.bluvo.azora.util.formatBytes

private enum class Period { Today, Week, Month }
private enum class SortBy { Total, Mobile, Wifi }

private fun AppUsage.forPeriod(p: Period): Traffic = when (p) {
    Period.Today -> today
    Period.Week -> week
    Period.Month -> month
}

@Composable
fun DataScreen(vm: MainViewModel) {
    val c = Azora.colors
    val ctx = LocalContext.current
    val usage = vm.usage
    var period by rememberSaveable { mutableStateOf(Period.Today) }
    var sortBy by rememberSaveable { mutableStateOf(SortBy.Total) }
    var descending by rememberSaveable { mutableStateOf(true) }

    val sorted = remember(usage, period, sortBy, descending) {
        val list = usage?.apps.orEmpty().filter { it.forPeriod(period).total > 0 }
        val key = { a: AppUsage ->
            val t = a.forPeriod(period)
            when (sortBy) {
                SortBy.Total -> t.total
                SortBy.Mobile -> t.mobile
                SortBy.Wifi -> t.wifi
            }
        }
        if (descending) list.sortedByDescending(key) else list.sortedBy(key)
    }
    val maxTotal = sorted.maxOfOrNull { it.forPeriod(period).total }?.coerceAtLeast(1L) ?: 1L
    val totals = usage?.totals
    val periodTotal = when (period) {
        Period.Today -> totals?.today
        Period.Week -> totals?.week
        Period.Month -> totals?.month
    } ?: Traffic()

    LazyColumn(
        Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(stringResource(R.string.data_title), color = c.text, fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.appear(0))
        }

        if (usage != null && !usage.hasUsageAccess) {
            item { PermissionCard({ openUsageAccessSettings(ctx) }, Modifier.appear(1)) }
        } else {
            item {
                Row(Modifier.fillMaxWidth().appear(1), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Chip(stringResource(R.string.period_today), period == Period.Today, Modifier.weight(1f)) { period = Period.Today }
                    Chip(stringResource(R.string.period_week), period == Period.Week, Modifier.weight(1f)) { period = Period.Week }
                    Chip(stringResource(R.string.period_month), period == Period.Month, Modifier.weight(1f)) { period = Period.Month }
                }
            }
            item {
                GlassCard(Modifier.fillMaxWidth().appear(2)) {
                    Text(stringResource(R.string.data_total), color = c.textDim, fontSize = 13.sp)
                    AnimatedCounter(periodTotal.total.toFloat(), fontSize = 30.sp) { formatBytes(it.toLong()) }
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth()) {
                        TotalPart(Modifier.weight(1f), true, stringResource(R.string.legend_mobile), periodTotal.mobile)
                        TotalPart(Modifier.weight(1f), false, stringResource(R.string.legend_wifi), periodTotal.wifi)
                    }
                    if (period == Period.Today && (usage?.otherToday ?: 0L) > 0L) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            stringResource(R.string.data_other, formatBytes(usage?.otherToday ?: 0L)),
                            color = c.textDim, fontSize = 12.sp
                        )
                    }
                }
            }
            item {
                Row(Modifier.fillMaxWidth().appear(3), verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.sort_label), color = c.textDim, fontSize = 12.sp)
                    Spacer(Modifier.width(8.dp))
                    Chip(stringResource(R.string.sort_total), sortBy == SortBy.Total) { sortBy = SortBy.Total }
                    Spacer(Modifier.width(6.dp))
                    Chip(stringResource(R.string.sort_mobile), sortBy == SortBy.Mobile) { sortBy = SortBy.Mobile }
                    Spacer(Modifier.width(6.dp))
                    Chip(stringResource(R.string.sort_wifi), sortBy == SortBy.Wifi) { sortBy = SortBy.Wifi }
                    Spacer(Modifier.weight(1f))
                    Box(
                        Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(c.track)
                            .clickable { descending = !descending },
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Rounded.SwapVert, null, tint = c.accent, modifier = Modifier.size(20.dp)) }
                }
                Text(
                    stringResource(if (descending) R.string.sort_desc else R.string.sort_asc),
                    color = c.textDim, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (sorted.isEmpty() && usage != null) {
                item {
                    Text(stringResource(R.string.data_empty), color = c.textDim, fontSize = 13.sp, modifier = Modifier.padding(vertical = 12.dp))
                }
            }
            items(sorted, key = { it.packageName }) { app ->
                AppDataRow(app, period, maxTotal)
            }
            item {
                Text(stringResource(R.string.data_note), color = c.textDim, fontSize = 11.sp, lineHeight = 17.sp, modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}

@Composable
private fun TotalPart(modifier: Modifier, mobile: Boolean, label: String, bytes: Long) {
    val c = Azora.colors
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(if (mobile) Icons.Rounded.SignalCellularAlt else Icons.Rounded.Wifi, null, tint = if (mobile) c.accent else c.accent2, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Column {
            Text(label, color = c.textDim, fontSize = 11.sp)
            Text(formatBytes(bytes), color = c.text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun AppDataRow(app: AppUsage, period: Period, maxTotal: Long) {
    val c = Azora.colors
    var expanded by remember { mutableStateOf(false) }
    val t = app.forPeriod(period)
    GlassCard(Modifier.fillMaxWidth(), onClick = { expanded = !expanded }, corner = 22.dp, contentPadding = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppIcon(app.packageName, 44.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(app.label, color = c.text, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, maxLines = 1)
                Spacer(Modifier.height(6.dp))
                AnimatedBar(t.total.toFloat() / maxTotal, Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                Row {
                    Text("${stringResource(R.string.legend_mobile)}: ${formatBytes(t.mobile)}", color = c.textDim, fontSize = 11.sp, modifier = Modifier.weight(1f))
                    Text("Wi-Fi: ${formatBytes(t.wifi)}", color = c.textDim, fontSize = 11.sp)
                }
            }
            Spacer(Modifier.width(10.dp))
            Text(formatBytes(t.total), color = c.accent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
        AnimatedVisibility(expanded) {
            Column(Modifier.padding(top = 12.dp)) {
                DetailLine(stringResource(R.string.row_today), app.today)
                DetailLine(stringResource(R.string.row_week), app.week)
                DetailLine(stringResource(R.string.row_month), app.month)
            }
        }
    }
}

@Composable
private fun DetailLine(label: String, t: Traffic) {
    val c = Azora.colors
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
        Text(label, color = c.textDim, fontSize = 12.sp, modifier = Modifier.width(60.dp))
        Text("${formatBytes(t.mobile)}  /  ${formatBytes(t.wifi)}", color = c.text, fontSize = 12.sp, modifier = Modifier.weight(1f))
        Text(formatBytes(t.total), color = c.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun Chip(text: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val c = Azora.colors
    val bg by animateColorAsState(if (selected) c.accent else c.track, label = "chipbg")
    Box(
        modifier.clip(RoundedCornerShape(14.dp)).background(bg).clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = if (selected) c.onAccent else c.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}
