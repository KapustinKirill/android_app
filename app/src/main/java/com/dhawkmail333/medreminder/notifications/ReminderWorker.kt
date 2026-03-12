package com.dhawkmail333.medreminder.notifications

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.dhawkmail333.medreminder.MainActivity
import com.dhawkmail333.medreminder.data.AppContainer
import com.dhawkmail333.medreminder.data.IntakeStatus
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class ReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val intakeId = inputData.getLong(NotificationHelper.EXTRA_INTAKE_ID, -1L)
        if (intakeId <= 0L) return Result.failure()

        val repository = AppContainer.repository(applicationContext)
        val payload = repository.reminderPayload(intakeId) ?: return Result.success()

        if (payload.status != IntakeStatus.PENDING) return Result.success()

        NotificationHelper.ensureChannel(applicationContext)
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return Result.success()
        }

        val timeLabel = Instant.ofEpochMilli(payload.scheduledAt)
            .atZone(ZoneId.systemDefault())
            .toLocalTime()
            .format(DateTimeFormatter.ofPattern("HH:mm"))

        val dosagePart = payload.dosage.takeIf { it.isNotBlank() }?.let { " ($it)" } ?: ""

        val openIntent = Intent(applicationContext, MainActivity::class.java)
        val openPendingIntent = PendingIntent.getActivity(
            applicationContext,
            intakeId.toInt(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val takeIntent = Intent(applicationContext, ReminderActionReceiver::class.java).apply {
            action = NotificationHelper.ACTION_TAKE
            putExtra(NotificationHelper.EXTRA_INTAKE_ID, intakeId)
        }

        val takePendingIntent = PendingIntent.getBroadcast(
            applicationContext,
            intakeId.toInt() + 10_000,
            takeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val skipIntent = Intent(applicationContext, ReminderActionReceiver::class.java).apply {
            action = NotificationHelper.ACTION_SKIP
            putExtra(NotificationHelper.EXTRA_INTAKE_ID, intakeId)
        }

        val skipPendingIntent = PendingIntent.getBroadcast(
            applicationContext,
            intakeId.toInt() + 20_000,
            skipIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(applicationContext, NotificationHelper.CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Пора принять лекарство")
            .setContentText("${payload.medicationName}$dosagePart • $timeLabel")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(openPendingIntent)
            .setAutoCancel(true)
            .addAction(0, "Принято", takePendingIntent)
            .addAction(0, "Пропустить", skipPendingIntent)
            .build()

        NotificationManagerCompat.from(applicationContext)
            .notify(intakeId.toInt(), notification)

        return Result.success()
    }
}
