package com.dhawkmail333.medreminder.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medications")
data class MedicationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val dosage: String,
    val notes: String,
    val startEpochDay: Long,
    val endEpochDay: Long?,
    val weekDaysMask: Int,
    val timesCsv: String,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
