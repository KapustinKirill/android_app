package com.dhawkmail333.medreminder.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface IntakeDao {
    @Query(
        """
        SELECT
            i.id AS intakeId,
            i.medicationId AS medicationId,
            m.name AS medicationName,
            m.dosage AS dosage,
            m.notes AS notes,
            i.scheduledAt AS scheduledAt,
            i.status AS status,
            i.takenAt AS takenAt
        FROM intakes i
        INNER JOIN medications m ON m.id = i.medicationId
        WHERE i.scheduledAt BETWEEN :fromMs AND :toMs
        ORDER BY i.scheduledAt ASC
        """
    )
    fun observeByRange(fromMs: Long, toMs: Long): Flow<List<IntakeWithMedication>>

    @Query(
        """
        SELECT
            i.id AS intakeId,
            i.medicationId AS medicationId,
            m.name AS medicationName,
            m.dosage AS dosage,
            m.notes AS notes,
            i.scheduledAt AS scheduledAt,
            i.status AS status,
            i.takenAt AS takenAt
        FROM intakes i
        INNER JOIN medications m ON m.id = i.medicationId
        WHERE i.status != 'PENDING'
        ORDER BY COALESCE(i.takenAt, i.scheduledAt) DESC
        LIMIT :limit
        """
    )
    fun observeHistory(limit: Int): Flow<List<IntakeWithMedication>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(entities: List<IntakeEntity>)

    @Query("DELETE FROM intakes WHERE medicationId = :medicationId AND scheduledAt >= :fromMs")
    suspend fun deleteFutureForMedication(medicationId: Long, fromMs: Long)

    @Query("UPDATE intakes SET status = :status, takenAt = :takenAt WHERE id = :id")
    suspend fun updateStatus(id: Long, status: IntakeStatus, takenAt: Long?): Int

    @Query(
        """
        UPDATE intakes
        SET status = :status, takenAt = :takenAt
        WHERE id = :id AND medicationId = :medicationId AND scheduledAt = :scheduledAt
        """
    )
    suspend fun updateStatusStrict(
        id: Long,
        medicationId: Long,
        scheduledAt: Long,
        status: IntakeStatus,
        takenAt: Long?
    ): Int

    @Query("UPDATE intakes SET status = 'MISSED' WHERE status = 'PENDING' AND scheduledAt < :deadlineMs")
    suspend fun markMissedBefore(deadlineMs: Long)

    @Query(
        """
        SELECT
            i.id AS intakeId,
            m.name AS medicationName,
            m.dosage AS dosage,
            i.scheduledAt AS scheduledAt,
            i.status AS status
        FROM intakes i
        INNER JOIN medications m ON m.id = i.medicationId
        WHERE i.status = 'PENDING'
          AND i.scheduledAt BETWEEN :fromMs AND :toMs
        ORDER BY i.scheduledAt ASC
        """
    )
    suspend fun getPendingForReminders(fromMs: Long, toMs: Long): List<ReminderPayload>

    @Query(
        """
        SELECT
            i.id AS intakeId,
            m.name AS medicationName,
            m.dosage AS dosage,
            i.scheduledAt AS scheduledAt,
            i.status AS status
        FROM intakes i
        INNER JOIN medications m ON m.id = i.medicationId
        WHERE i.id = :intakeId
        LIMIT 1
        """
    )
    suspend fun getReminderPayload(intakeId: Long): ReminderPayload?
}
