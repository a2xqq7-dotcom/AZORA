package com.bluvo.azora.ui

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.DataUsage
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import com.bluvo.azora.MainViewModel
import com.bluvo.azora.R
import com.bluvo.azora.ui.components.AzoraBackground
import com.bluvo.azora.ui.components.GlassCard
import com.bluvo.azora.ui.screens.AboutScreen
import com.bluvo.azora.ui.screens.AppsScreen
import com.bluvo.azora.ui.screens.BatteryScreen
import com.bluvo.azora.ui.screens.DataScreen
import com.bluvo.azora.ui.screens.HomeScreen
import com.bluvo.azora.ui.screens.SettingsScreen
import com.bluvo.azora.ui.screens.SplashScreen
import com.bluvo.azora.ui.theme.Azora
import com.bluvo.azora.ui.theme.AzoraTheme

private data class NavItem(@StringRes val label: Int, val icon: ImageVector)

@Composable
fun AzoraApp(vm: MainViewModel) {
    val dark = when (vm.themeMode) {
        1 -> false
        2 -> true
        else -> isSystemInDarkTheme()
    }
    val view = LocalView.current
    SideEffect {
        val w = (view.context as? Activity)?.window
        if (w != null) {
            val ctrl = WindowCompat.getInsetsController(w, view)
            ctrl.isAppearanceLightStatusBars = !dark
            ctrl.isAppearanceLightNavigationBars = !dark
        }
    }

    AzoraTheme(dark) {
        val ctx = LocalContext.current
        var splash by rememberSaveable { mutableStateOf(true) }
        var tab by rememberSaveable { mutableIntStateOf(0) }
        var about by rememberSaveable { mutableStateOf(false) }

        val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
        LaunchedEffect(splash) {
            if (!splash && Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        BackHandler(enabled = about) { about = false }

        AnimatedContent(
            targetState = splash,
            transitionSpec = { fadeIn(tween(600)) togetherWith fadeOut(tween(450)) },
            label = "root"
        ) { isSplash ->
            if (isSplash) {
                SplashScreen(onDone = { splash = false })
            } else {
                AzoraBackground {
                    AnimatedContent(
                        targetState = if (about) 99 else tab,
                        transitionSpec = {
                            (fadeIn(tween(350)) + slideInVertically(tween(350)) { it / 24 }) togetherWith fadeOut(tween(180))
                        },
                        label = "pages"
                    ) { page ->
                        when (page) {
                            0 -> HomeScreen(vm)
                            1 -> DataScreen(vm)
                            2 -> BatteryScreen(vm)
                            3 -> AppsScreen(vm)
                            4 -> SettingsScreen(vm, onOpenAbout = { about = true })
                            else -> AboutScreen(onBack = { about = false })
                        }
                    }
                    if (!about) {
                        AzoraBottomBar(
                            selected = tab,
                            onSelect = { tab = it },
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AzoraBottomBar(selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val items = listOf(
        NavItem(R.string.nav_home, Icons.Rounded.Home),
        NavItem(R.string.nav_data, Icons.Rounded.DataUsage),
        NavItem(R.string.nav_battery, Icons.Rounded.BatteryChargingFull),
        NavItem(R.string.nav_apps, Icons.Rounded.Apps),
        NavItem(R.string.nav_settings, Icons.Rounded.Settings),
    )
    GlassCard(
        modifier.navigationBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp).fillMaxWidth(),
        corner = 30.dp,
        contentPadding = 8.dp
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            items.forEachIndexed { i, item -> NavButton(item, i == selected) { onSelect(i) } }
        }
    }
}

@Composable
private fun RowScope.NavButton(item: NavItem, selected: Boolean, onClick: () -> Unit) {
    val c = Azora.colors
    val bg by animateColorAsState(if (selected) c.accent.copy(alpha = 0.18f) else Color.Transparent, tween(250), label = "navbg")
    val fg by animateColorAsState(if (selected) c.accent else c.textDim, tween(250), label = "navfg")
    Column(
        Modifier
            .weight(1f)
            .clip(RoundedCornerShape(22.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(item.icon, null, tint = fg, modifier = Modifier.size(24.dp))
        Text(
            stringResource(item.label), color = fg, fontSize = 10.sp, maxLines = 1,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}
