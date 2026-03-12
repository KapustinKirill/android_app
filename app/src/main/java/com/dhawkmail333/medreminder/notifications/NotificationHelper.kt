package com.dhawkmail333.medreminder.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build

object NotificationHelper {
    const val CHANNEL_ID = "medicine_reminders"
    const val CHANNEL_NAME = "Напоминания о лекарствах"
    const val CHANNEL_DESC = "Уведомления о приеме лекарств"

    const val ACTION_TAKE = "com.dhawkmail333.medreminder.action.TAKE"
    const val ACTION_SKIP = "com.dhawkmail333.medreminder.action.SKIP"
    const val EXTRA_INTAKE_ID = "extra_intake_id"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = CHANNEL_DESC
        }

        manager.createNotificationChannel(channel)
    }
}
