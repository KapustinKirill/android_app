package com.dhawkmail333.medreminder.data

import java.time.DayOfWeek
import java.time.LocalTime

fun encodeTimes(times: List<LocalTime>): String {
    return times
        .distinct()
        .sorted()
        .joinToString(",") { it.toString() }
}

fun decodeTimes(csv: String): List<LocalTime> {
    if (csv.isBlank()) return emptyList()
    return csv
        .split(",")
        .mapNotNull {
            runCatching { LocalTime.parse(it.trim()) }.getOrNull()
        }
        .distinct()
        .sorted()
}

fun encodeWeekDays(days: Set<DayOfWeek>): Int {
    var mask = 0
    days.forEach { day ->
        mask = mask or (1 shl (day.value - 1))
    }
    return mask
}

fun decodeWeekDays(mask: Int): Set<DayOfWeek> {
    return DayOfWeek.entries.filter { day ->
        mask and (1 shl (day.value - 1)) != 0
    }.toSet()
}

fun Int.includes(day: DayOfWeek): Boolean {
    return this and (1 shl (day.value - 1)) != 0
}
