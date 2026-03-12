package com.dhawkmail333.medreminder

import android.app.Application
import com.dhawkmail333.medreminder.notifications.NotificationHelper
import com.dhawkmail333.medreminder.notifications.ReminderScheduler

class MedicationApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationHelper.ensureChannel(this)
        ReminderScheduler.requestResync(this)
    }
}
