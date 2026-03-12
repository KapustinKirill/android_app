package com.dhawkmail333.medreminder.notifications

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.dhawkmail333.medreminder.data.AppContainer
import java.util.concurrent.TimeUnit

object ReminderScheduler {
    private const val RESYNC_WORK_NAME = "reminder_resync"
    private const val REMINDER_UNIQUE_PREFIX = "intake_reminder_"

    fun requestResync(context: Context) {
        val work = OneTimeWorkRequestBuilder<ReminderResyncWorker>().build()
        WorkManager.getInstance(context)
            .enqueueUniqueWork(RESYNC_WORK_NAME, ExistingWorkPolicy.REPLACE, work)
    }

    suspend fun syncUpcoming(context: Context) {
        val repository = AppContainer.repository(context)
        val pending = repository.pendingReminders(hoursAhead = 36)
        val now = System.currentTimeMillis()
        val workManager = WorkManager.getInstance(context)

        pending.forEach { reminder ->
            val delayMs = (reminder.scheduledAt - now).coerceAtLeast(0L)
            val request = OneTimeWorkRequestBuilder<ReminderWorker>()
                .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                .setInputData(workDataOf(NotificationHelper.EXTRA_INTAKE_ID to reminder.intakeId))
                .build()

            workManager.enqueueUniqueWork(
                "$REMINDER_UNIQUE_PREFIX${reminder.intakeId}",
                ExistingWorkPolicy.REPLACE,
                request
            )
        }
    }
}
