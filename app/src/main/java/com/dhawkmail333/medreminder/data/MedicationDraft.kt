package com.dhawkmail333.medreminder.data

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

data class MedicationDraft(
    val id: Long? = null,
    val name: String = "",
    val dosage: String = "",
    val notes: String = "",
    val startDate: LocalDate = LocalDate.now(),
    val endDate: LocalDate? = null,
    val weekDays: Set<DayOfWeek> = DayOfWeek.entries.toSet(),
    val times: List<LocalTime> = listOf(LocalTime.of(9, 0), LocalTime.of(21, 0)),
    val isActive: Boolean = true
)
