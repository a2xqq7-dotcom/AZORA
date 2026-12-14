package com.bluvo.azora.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.bluvo.azora.AppConfig
import java.util.concurrent.TimeUnit

class UsageWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        return try {
            LimitChecker(applicationContext).run()
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }
}

object Scheduler {
    private const val NAME = "azora_usage_check"

    fun schedule(context: Context) {
        val request = PeriodicWorkRequestBuilder<UsageWorker>(AppConfig.BACKGROUND_CHECK_MINUTES, TimeUnit.MINUTES).build()
        WorkManager.getInstance(context.applicationContext)
            .enqueueUniquePeriodicWork(NAME, ExistingPeriodicWorkPolicy.KEEP, request)
    }
}
