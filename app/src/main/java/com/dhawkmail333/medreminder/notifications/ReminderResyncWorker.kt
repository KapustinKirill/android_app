package com.dhawkmail333.medreminder.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.dhawkmail333.medreminder.data.AppContainer

class ReminderResyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val repository = AppContainer.repository(applicationContext)
        repository.refreshMissed()
        repository.ensureFutureWindow()
        ReminderScheduler.syncUpcoming(applicationContext)
        return Result.success()
    }
}
