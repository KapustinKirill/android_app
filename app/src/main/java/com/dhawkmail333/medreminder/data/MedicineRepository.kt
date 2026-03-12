package com.dhawkmail333.medreminder.data

import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.max
import kotlin.math.min

class MedicineRepository(
    private val medicationDao: MedicationDao,
    private val intakeDao: IntakeDao,
    private val zoneId: ZoneId = ZoneId.systemDefault()
) {
    fun observeMedications(): Flow<List<MedicationEntity>> = medicationDao.observeAll()

    fun observeIntakesForDate(date: LocalDate): Flow<List<IntakeWithMedication>> {
        val startMs = date.atStartOfDay(zoneId).toInstant().toEpochMilli()
        val endMs = date.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli() - 1
        return intakeDao.observeByRange(startMs, endMs)
    }

    fun observeHistory(limit: Int = 120): Flow<List<IntakeWithMedication>> {
        return intakeDao.observeHistory(limit = limit)
    }

    suspend fun upsertMedication(draft: MedicationDraft): Long {
        val sanitizedTimes = draft.times.distinct().sorted()
        require(draft.name.isNotBlank()) { "Medication name is required" }
        require(sanitizedTimes.isNotEmpty()) { "At least one time is required" }
        require(draft.weekDays.isNotEmpty()) { "At least one weekday is required" }

        val entity = MedicationEntity(
            id = draft.id ?: 0,
            name = draft.name.trim(),
            dosage = draft.dosage.trim(),
            notes = draft.notes.trim(),
            startEpochDay = draft.startDate.toEpochDay(),
            endEpochDay = draft.endDate?.toEpochDay(),
            weekDaysMask = encodeWeekDays(draft.weekDays),
            timesCsv = encodeTimes(sanitizedTimes),
            isActive = draft.isActive
        )

        val medicationId = if (draft.id == null) {
            medicationDao.insert(entity)
        } else {
            val existing = medicationDao.getById(draft.id)
            medicationDao.update(
                entity.copy(
                    createdAt = existing?.createdAt ?: System.currentTimeMillis()
                )
            )
            draft.id
        }

        regenerateUpcomingIntakes(medicationId, entity.copy(id = medicationId))
        return medicationId
    }

    suspend fun deleteMedication(id: Long) {
        medicationDao.deleteById(id)
    }

    suspend fun setMedicationActive(id: Long, active: Boolean) {
        val existing = medicationDao.getById(id) ?: return
        medicationDao.update(existing.copy(isActive = active))

        val startOfTodayMs = LocalDate.now(zoneId)
            .atStartOfDay(zoneId)
            .toInstant()
            .toEpochMilli()

        if (active) {
            regenerateUpcomingIntakes(id, existing.copy(isActive = true))
        } else {
            intakeDao.deleteFutureForMedication(id, startOfTodayMs)
        }
    }

    suspend fun markTaken(intakeId: Long) {
        intakeDao.updateStatus(
            id = intakeId,
            status = IntakeStatus.TAKEN,
            takenAt = System.currentTimeMillis()
        )
    }

    suspend fun markTaken(item: IntakeWithMedication) {
        val now = System.currentTimeMillis()
        val updatedRows = intakeDao.updateStatusStrict(
            id = item.intakeId,
            medicationId = item.medicationId,
            scheduledAt = item.scheduledAt,
            status = IntakeStatus.TAKEN,
            takenAt = now
        )

        if (updatedRows == 0) {
            intakeDao.updateStatus(
                id = item.intakeId,
                status = IntakeStatus.TAKEN,
                takenAt = now
            )
        }
    }

    suspend fun markSkipped(intakeId: Long) {
        intakeDao.updateStatus(
            id = intakeId,
            status = IntakeStatus.SKIPPED,
            takenAt = null
        )
    }

    suspend fun markSkipped(item: IntakeWithMedication) {
        val updatedRows = intakeDao.updateStatusStrict(
            id = item.intakeId,
            medicationId = item.medicationId,
            scheduledAt = item.scheduledAt,
            status = IntakeStatus.SKIPPED,
            takenAt = null
        )

        if (updatedRows == 0) {
            intakeDao.updateStatus(
                id = item.intakeId,
                status = IntakeStatus.SKIPPED,
                takenAt = null
            )
        }
    }

    suspend fun refreshMissed(cutoffMinutes: Long = 120) {
        val deadlineMs = System.currentTimeMillis() - cutoffMinutes * 60_000L
        intakeDao.markMissedBefore(deadlineMs)
    }

    suspend fun ensureFutureWindow(daysAhead: Long = 90) {
        val todayEpochDay = LocalDate.now(zoneId).toEpochDay()
        val toEpochDay = todayEpochDay + daysAhead

        medicationDao.getAllActive().forEach { medication ->
            val generated = generateIntakes(
                medication = medication,
                fromEpochDay = todayEpochDay,
                toEpochDay = toEpochDay
            )
            intakeDao.insertAll(generated)
        }
    }

    suspend fun pendingReminders(hoursAhead: Long = 36): List<ReminderPayload> {
        val now = System.currentTimeMillis()
        val horizon = now + hoursAhead * 3_600_000L
        return intakeDao.getPendingForReminders(
            fromMs = now - 2 * 3_600_000L,
            toMs = horizon
        )
    }

    suspend fun reminderPayload(intakeId: Long): ReminderPayload? {
        return intakeDao.getReminderPayload(intakeId)
    }

    private suspend fun regenerateUpcomingIntakes(medicationId: Long, medication: MedicationEntity) {
        val today = LocalDate.now(zoneId)
        val fromEpochDay = max(today.toEpochDay(), medication.startEpochDay)
        val toEpochDay = today.plusDays(90).toEpochDay()
        val startOfTodayMs = today.atStartOfDay(zoneId).toInstant().toEpochMilli()

        intakeDao.deleteFutureForMedication(medicationId, startOfTodayMs)

        if (!medication.isActive) return

        val generated = generateIntakes(
            medication = medication,
            fromEpochDay = fromEpochDay,
            toEpochDay = toEpochDay
        )

        intakeDao.insertAll(generated)
    }

    private fun generateIntakes(
        medication: MedicationEntity,
        fromEpochDay: Long,
        toEpochDay: Long
    ): List<IntakeEntity> {
        if (!medication.isActive) return emptyList()

        val end = medication.endEpochDay?.let { min(it, toEpochDay) } ?: toEpochDay
        if (end < fromEpochDay) return emptyList()

        val times = decodeTimes(medication.timesCsv)
        if (times.isEmpty()) return emptyList()

        val intakes = mutableListOf<IntakeEntity>()

        for (day in fromEpochDay..end) {
            val date = LocalDate.ofEpochDay(day)
            if (!medication.weekDaysMask.includes(date.dayOfWeek)) continue

            times.forEach { time ->
                val scheduledAt = date
                    .atTime(time)
                    .atZone(zoneId)
                    .toInstant()
                    .toEpochMilli()

                intakes += IntakeEntity(
                    medicationId = medication.id,
                    scheduledAt = scheduledAt,
                    status = IntakeStatus.PENDING
                )
            }
        }

        return intakes
    }
}

fun MedicationEntity.toDraft(): MedicationDraft {
    return MedicationDraft(
        id = id,
        name = name,
        dosage = dosage,
        notes = notes,
        startDate = LocalDate.ofEpochDay(startEpochDay),
        endDate = endEpochDay?.let(LocalDate::ofEpochDay),
        weekDays = decodeWeekDays(weekDaysMask),
        times = decodeTimes(timesCsv),
        isActive = isActive
    )
}
