package com.dhawkmail333.medreminder.data

import android.content.Context

object AppContainer {
    @Volatile
    private var repository: MedicineRepository? = null

    fun repository(context: Context): MedicineRepository {
        return repository ?: synchronized(this) {
            repository ?: run {
                val database = AppDatabase.getInstance(context.applicationContext)
                MedicineRepository(
                    medicationDao = database.medicationDao(),
                    intakeDao = database.intakeDao()
                )
            }.also { repository = it }
        }
    }
}
