package com.dhawkmail333.medreminder.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dhawkmail333.medreminder.data.AppContainer
import com.dhawkmail333.medreminder.data.IntakeWithMedication
import com.dhawkmail333.medreminder.data.MedicationDraft
import com.dhawkmail333.medreminder.data.MedicationEntity
import com.dhawkmail333.medreminder.notifications.ReminderScheduler
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AppContainer.repository(application)
    private val zoneId = ZoneId.systemDefault()

    private val dateFlow = MutableStateFlow(LocalDate.now(zoneId))

    val medications: StateFlow<List<MedicationEntity>> = repository.observeMedications()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val todayIntakes: StateFlow<List<IntakeWithMedication>> = dateFlow
        .flatMapLatest { date -> repository.observeIntakesForDate(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val history: StateFlow<List<IntakeWithMedication>> = repository.observeHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _messages = MutableSharedFlow<String>()
    val messages = _messages.asSharedFlow()

    init {
        refreshAll()
    }

    fun refreshAll() {
        viewModelScope.launch {
            dateFlow.value = LocalDate.now(zoneId)
            repository.refreshMissed()
            repository.ensureFutureWindow()
            ReminderScheduler.syncUpcoming(getApplication())
        }
    }

    fun saveMedication(draft: MedicationDraft) {
        viewModelScope.launch {
            runCatching {
                repository.upsertMedication(draft)
                repository.refreshMissed()
                repository.ensureFutureWindow()
                ReminderScheduler.syncUpcoming(getApplication())
            }.onSuccess {
                _messages.emit("Схема сохранена")
            }.onFailure {
                _messages.emit("Ошибка сохранения: ${it.message ?: "неизвестная ошибка"}")
            }
        }
    }

    fun deleteMedication(id: Long) {
        viewModelScope.launch {
            repository.deleteMedication(id)
            ReminderScheduler.syncUpcoming(getApplication())
            _messages.emit("Схема удалена")
        }
    }

    fun setMedicationActive(id: Long, active: Boolean) {
        viewModelScope.launch {
            repository.setMedicationActive(id, active)
            ReminderScheduler.syncUpcoming(getApplication())
        }
    }

    fun markTaken(item: IntakeWithMedication) {
        viewModelScope.launch {
            repository.markTaken(item)
            ReminderScheduler.syncUpcoming(getApplication())
        }
    }

    fun markSkipped(item: IntakeWithMedication) {
        viewModelScope.launch {
            repository.markSkipped(item)
            ReminderScheduler.syncUpcoming(getApplication())
        }
    }
}
