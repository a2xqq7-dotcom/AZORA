package com.bluvo.azora

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.bluvo.azora.data.BatteryState
import com.bluvo.azora.data.Prefs
import com.bluvo.azora.data.UsageRepository
import com.bluvo.azora.data.UsageSnapshot
import com.bluvo.azora.work.LimitChecker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = UsageRepository(app)
    private val prefs = Prefs(app)

    var usage by mutableStateOf<UsageSnapshot?>(null); private set
    var battery by mutableStateOf<BatteryState>(repo.readBattery()); private set
    var loading by mutableStateOf(false); private set
    /** Incremented on each refresh so screens can re-check system state (e.g. notification permission). */
    var refreshCount by mutableIntStateOf(0); private set

    var limitBytes by mutableLongStateOf(prefs.limitBytes); private set
    var includeWifi by mutableStateOf(prefs.includeWifi); private set
    var alertsEnabled by mutableStateOf(prefs.alertsEnabled); private set
    var heavyAlerts by mutableStateOf(prefs.heavyAlerts); private set
    var themeMode by mutableIntStateOf(prefs.themeMode); private set

    fun refresh() {
        refreshCount++
        battery = repo.readBattery()
        if (loading) return
        loading = true
        viewModelScope.launch {
            val snap = withContext(Dispatchers.IO) {
                val s = repo.load(full = true)
                try { LimitChecker(getApplication<Application>()).run(s) } catch (_: Exception) {}
                s
            }
            usage = snap
            loading = false
        }
    }

    private fun recheck() {
        viewModelScope.launch(Dispatchers.IO) {
            try { LimitChecker(getApplication<Application>()).run() } catch (_: Exception) {}
        }
    }

    fun setLimit(bytes: Long) {
        prefs.limitBytes = bytes; limitBytes = bytes
        prefs.notifyLevel = 0
        recheck()
    }

    fun updateIncludeWifi(v: Boolean) {
        prefs.includeWifi = v; includeWifi = v
        prefs.notifyLevel = 0
        recheck()
    }

    fun setAlerts(v: Boolean) { prefs.alertsEnabled = v; alertsEnabled = v }
    fun updateHeavyAlerts(v: Boolean) { prefs.heavyAlerts = v; heavyAlerts = v }
    fun setTheme(mode: Int) { prefs.themeMode = mode; themeMode = mode }
}
