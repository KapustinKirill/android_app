package com.dhawkmail333.medreminder.data

import androidx.room.ColumnInfo

data class IntakeWithMedication(
    @ColumnInfo(name = "intakeId") val intakeId: Long,
    @ColumnInfo(name = "medicationId") val medicationId: Long,
    @ColumnInfo(name = "medicationName") val medicationName: String,
    @ColumnInfo(name = "dosage") val dosage: String,
    @ColumnInfo(name = "notes") val notes: String,
    @ColumnInfo(name = "scheduledAt") val scheduledAt: Long,
    @ColumnInfo(name = "status") val status: IntakeStatus,
    @ColumnInfo(name = "takenAt") val takenAt: Long?
)

data class ReminderPayload(
    @ColumnInfo(name = "intakeId") val intakeId: Long,
    @ColumnInfo(name = "medicationName") val medicationName: String,
    @ColumnInfo(name = "dosage") val dosage: String,
    @ColumnInfo(name = "scheduledAt") val scheduledAt: Long,
    @ColumnInfo(name = "status") val status: IntakeStatus
)
