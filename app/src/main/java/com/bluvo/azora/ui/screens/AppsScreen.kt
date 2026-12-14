package com.bluvo.azora.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bluvo.azora.MainViewModel
import com.bluvo.azora.R
import com.bluvo.azora.ui.components.AppIcon
import com.bluvo.azora.ui.components.GlassButton
import com.bluvo.azora.ui.components.GlassCard
import com.bluvo.azora.ui.components.IconBadge
import com.bluvo.azora.ui.components.appear
import com.bluvo.azora.ui.components.durationText
import com.bluvo.azora.ui.theme.Azora
import com.bluvo.azora.util.formatBytes

/** Opens the system "App info" page so the user can choose Force stop themselves. */
fun openAppInfo(ctx: android.content.Context, packageName: String) {
    try {
        ctx.startActivity(
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    } catch (_: Exception) {
        Toast.makeText(ctx, ctx.getString(R.string.apps_open_failed), Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun AppsScreen(vm: MainViewModel) {
    val c = Azora.colors
    val ctx = LocalContext.current
    var query by rememberSaveable { mutableStateOf("") }
    val all = vm.usage?.apps.orEmpty()
    val list = remember(all, query) {
        val q = query.trim()
        val base = if (q.isEmpty()) all else all.filter {
            it.label.contains(q, ignoreCase = true) || it.packageName.contains(q, ignoreCase = true)
        }
        base.sortedByDescending { it.today.total }
    }

    LazyColumn(
        Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth().appear(0), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.apps_title), color = c.text, fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text(stringResource(R.string.apps_count, list.size), color = c.textDim, fontSize = 13.sp)
            }
        }
        item {
            GlassCard(Modifier.fillMaxWidth().appear(1), corner = 20.dp, contentPadding = 14.dp) {
                BasicTextField(
                    value = query, onValueChange = { query = it }, singleLine = true,
                    textStyle = TextStyle(color = c.text, fontSize = 15.sp),
                    cursorBrush = SolidColor(c.accent),
                    decorationBox = { inner ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Search, null, tint = c.textDim, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(10.dp))
                            Box(Modifier.weight(1f)) {
                                if (query.isEmpty()) Text(stringResource(R.string.apps_search_hint), color = c.textDim, fontSize = 15.sp)
                                inner()
                            }
                        }
                    }
                )
            }
        }
        item {
            GlassCard(Modifier.fillMaxWidth().appear(2), corner = 22.dp, contentPadding = 14.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Rounded.Info)
                    Spacer(Modifier.width(12.dp))
                    Text(stringResource(R.string.apps_info_title), color = c.text, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.apps_info_text), color = c.textDim, fontSize = 12.sp, lineHeight = 19.sp)
            }
        }
        if (list.isEmpty()) {
            item { Text(stringResource(R.string.apps_empty), color = c.textDim, fontSize = 13.sp) }
        }
        items(list, key = { it.packageName }) { app ->
            GlassCard(Modifier.fillMaxWidth(), corner = 22.dp, contentPadding = 14.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AppIcon(app.packageName, 46.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(app.label, color = c.text, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, maxLines = 1)
                        Text(app.packageName, color = c.textDim, fontSize = 10.sp, maxLines = 1)
                        if (vm.usage?.hasUsageAccess == true) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                stringResource(R.string.apps_today_data, formatBytes(app.today.total)) + "  •  " +
                                    stringResource(R.string.apps_today_screen, durationText(app.foregroundTodayMs)),
                                color = c.textDim, fontSize = 11.sp
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    GlassButton(stringResource(R.string.apps_manage), { openAppInfo(ctx, app.packageName) })
                }
            }
        }
    }
}
