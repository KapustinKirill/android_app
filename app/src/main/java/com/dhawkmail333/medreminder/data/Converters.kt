package com.dhawkmail333.medreminder.data

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromIntakeStatus(value: IntakeStatus): String = value.name

    @TypeConverter
    fun toIntakeStatus(value: String): IntakeStatus = IntakeStatus.valueOf(value)
}
