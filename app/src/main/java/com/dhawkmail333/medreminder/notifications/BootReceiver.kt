package com.dhawkmail333.medreminder.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        NotificationHelper.ensureChannel(context)
        ReminderScheduler.requestResync(context)
    }
}
