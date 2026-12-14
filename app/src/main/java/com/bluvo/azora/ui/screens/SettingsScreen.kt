package com.bluvo.azora.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import com.bluvo.azora.MainViewModel
import com.bluvo.azora.R
import com.bluvo.azora.data.UsageRepository
import com.bluvo.azora.ui.components.GlassButton
import com.bluvo.azora.ui.components.GlassCard
import com.bluvo.azora.ui.components.RightsFooter
import com.bluvo.azora.ui.components.SectionTitle
import com.bluvo.azora.ui.components.appear
import com.bluvo.azora.ui.theme.Azora
import com.bluvo.azora.util.GB
import com.bluvo.azora.util.MB
import com.bluvo.azora.util.formatBytes

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(vm: MainViewModel, onOpenAbout: () -> Unit) {
    val c = Azora.colors
    val ctx = LocalContext.current
    var customDialog by remember { mutableStateOf(false) }

    val presets = listOf(500 * MB, 1 * GB, 2 * GB, 5 * GB)
    val limit = vm.limitBytes
    val isCustom = limit > 0 && limit !in presets
    val notifEnabled = remember(vm.refreshCount) { NotificationManagerCompat.from(ctx).areNotificationsEnabled() }
    val accessGranted = remember(vm.refreshCount) { UsageRepository(ctx).hasUsageAccess() }

    fun launch(intent: Intent) {
        try { ctx.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) {}
    }

    LazyColumn(
        Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { Text(stringResource(R.string.set_title), color = c.text, fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.appear(0)) }

        item {
            GlassCard(Modifier.fillMaxWidth().appear(1)) {
                SectionTitle(stringResource(R.string.set_appearance))
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Chip(stringResource(R.string.theme_system), vm.themeMode == 0, Modifier.weight(1f)) { vm.setTheme(0) }
                    Chip(stringResource(R.string.theme_light), vm.themeMode == 1, Modifier.weight(1f)) { vm.setTheme(1) }
                    Chip(stringResource(R.string.theme_dark), vm.themeMode == 2, Modifier.weight(1f)) { vm.setTheme(2) }
                }
            }
        }

        item {
            GlassCard(Modifier.fillMaxWidth().appear(2)) {
                SectionTitle(stringResource(R.string.set_limit_title))
                Spacer(Modifier.height(12.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    presets.forEach { p -> Chip(formatBytes(p).replace(".00", "").replace(".0", ""), limit == p) { vm.setLimit(p) } }
                    Chip(
                        if (isCustom) stringResource(R.string.limit_custom_current, formatBytes(limit)) else stringResource(R.string.limit_custom),
                        isCustom
                    ) { customDialog = true }
                    Chip(stringResource(R.string.limit_none), limit <= 0L) { vm.setLimit(0L) }
                }
                Spacer(Modifier.height(14.dp))
                SwitchRow(stringResource(R.string.limit_include_wifi), stringResource(R.string.limit_include_wifi_sub), vm.includeWifi) { vm.updateIncludeWifi(it) }
                Spacer(Modifier.height(10.dp))
                Text(stringResource(R.string.limit_note), color = c.textDim, fontSize = 12.sp, lineHeight = 19.sp)
                Spacer(Modifier.height(12.dp))
                GlassButton(stringResource(R.string.limit_open_system), { launch(Intent(Settings.ACTION_DATA_USAGE_SETTINGS)) }, filled = false)
            }
        }

        item {
            GlassCard(Modifier.fillMaxWidth().appear(3)) {
                SectionTitle(stringResource(R.string.set_alerts_title))
                Spacer(Modifier.height(10.dp))
                SwitchRow(stringResource(R.string.alerts_enable), stringResource(R.string.alerts_enable_sub), vm.alertsEnabled) { vm.setAlerts(it) }
                Spacer(Modifier.height(10.dp))
                SwitchRow(stringResource(R.string.alerts_heavy), stringResource(R.string.alerts_heavy_sub), vm.heavyAlerts) { vm.updateHeavyAlerts(it) }
                Spacer(Modifier.height(10.dp))
                Text(stringResource(R.string.alerts_background_note), color = c.textDim, fontSize = 12.sp, lineHeight = 19.sp)
                if (!notifEnabled) {
                    Spacer(Modifier.height(12.dp))
                    Text(stringResource(R.string.alerts_perm_missing), color = c.warn, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    GlassButton(stringResource(R.string.alerts_perm_button), {
                        launch(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, ctx.packageName))
                    })
                }
            }
        }

        item {
            GlassCard(Modifier.fillMaxWidth().appear(4)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        SectionTitle(stringResource(R.string.set_access_title))
                        Spacer(Modifier.height(4.dp))
                        Text(
                            stringResource(if (accessGranted) R.string.access_granted else R.string.access_missing),
                            color = if (accessGranted) c.ok else c.warn, fontSize = 13.sp, fontWeight = FontWeight.SemiBold
                        )
                    }
                    GlassButton(stringResource(R.string.access_open), { openUsageAccessSettings(ctx) }, filled = !accessGranted)
                }
            }
        }

        item {
            GlassCard(Modifier.fillMaxWidth().appear(5), onClick = onOpenAbout) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SectionTitle(stringResource(R.string.set_about), Modifier.weight(1f))
                    Text("AZORA", color = c.accent, fontWeight = FontWeight.Bold, letterSpacing = 2.sp, fontSize = 13.sp)
                }
            }
        }

        item { RightsFooter(Modifier.fillMaxWidth().padding(top = 6.dp)) }
    }

    if (customDialog) {
        CustomLimitDialog(
            onDismiss = { customDialog = false },
            onConfirm = { bytes -> vm.setLimit(bytes); customDialog = false }
        )
    }
}

@Composable
private fun SwitchRow(title: String, subtitle: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    val c = Azora.colors
    Row(Modifier.fillMaxWidth().clickable { onChecked(!checked) }, verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, color = c.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = c.textDim, fontSize = 12.sp, lineHeight = 17.sp)
        }
        Spacer(Modifier.width(10.dp))
        Switch(
            checked = checked, onCheckedChange = onChecked,
            colors = SwitchDefaults.colors(
                checkedThumbColor = c.onAccent, checkedTrackColor = c.accent,
                uncheckedThumbColor = c.textDim, uncheckedTrackColor = c.track, uncheckedBorderColor = c.textDim
            )
        )
    }
}

@Composable
private fun CustomLimitDialog(onDismiss: () -> Unit, onConfirm: (Long) -> Unit) {
    val c = Azora.colors
    var text by remember { mutableStateOf("") }
    var gb by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.bgMid,
        title = { Text(stringResource(R.string.limit_dialog_title), color = c.text, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                OutlinedTextField(
                    value = text, onValueChange = { text = it; error = false }, singleLine = true,
                    label = { Text(stringResource(R.string.limit_dialog_hint)) },
                    isError = error,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                if (error) Text(stringResource(R.string.limit_dialog_error), color = c.danger, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Chip(stringResource(R.string.unit_mb), !gb) { gb = false }
                    Chip(stringResource(R.string.unit_gb), gb) { gb = true }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val v = text.replace(',', '.').toDoubleOrNull()
                if (v == null || v <= 0.0 || v > 1_000_000.0) error = true
                else onConfirm((v * (if (gb) GB else MB)).toLong())
            }) { Text(stringResource(R.string.ok), color = c.accent) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel), color = c.textDim) } }
    )
}
