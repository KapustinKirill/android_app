package com.dhawkmail333.medreminder.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import com.dhawkmail333.medreminder.data.AppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val intakeId = intent.getLongExtra(NotificationHelper.EXTRA_INTAKE_ID, -1L)
        if (intakeId <= 0L) return

        val appContext = context.applicationContext
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repository = AppContainer.repository(appContext)
                when (intent.action) {
                    NotificationHelper.ACTION_TAKE -> repository.markTaken(intakeId)
                    NotificationHelper.ACTION_SKIP -> repository.markSkipped(intakeId)
                }

                NotificationManagerCompat.from(appContext).cancel(intakeId.toInt())
                ReminderScheduler.requestResync(appContext)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
