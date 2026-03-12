package com.dhawkmail333.medreminder.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dhawkmail333.medreminder.data.IntakeStatus
import com.dhawkmail333.medreminder.data.IntakeWithMedication
import com.dhawkmail333.medreminder.data.MedicationDraft
import com.dhawkmail333.medreminder.data.MedicationEntity
import com.dhawkmail333.medreminder.data.decodeTimes
import com.dhawkmail333.medreminder.data.decodeWeekDays
import com.dhawkmail333.medreminder.data.toDraft
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.flow.collectLatest
import kotlin.math.abs

private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
private val dateFormatter = DateTimeFormatter.ofPattern("dd MMM", Locale("ru"))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: AppViewModel) {
    val medications by viewModel.medications.collectAsStateWithLifecycle()
    val todayIntakes by viewModel.todayIntakes.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var editingDraft by remember { mutableStateOf<MedicationDraft?>(null) }
    var deletingMedication by remember { mutableStateOf<MedicationEntity?>(null) }

    LaunchedEffect(Unit) {
        viewModel.messages.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Мои лекарства") })
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            if (selectedTab == 1) {
                FloatingActionButton(
                    onClick = { editingDraft = MedicationDraft() }
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Добавить")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Сегодня") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Схемы") }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("История") }
                )
            }

            when (selectedTab) {
                0 -> TodayTab(
                    intakes = todayIntakes,
                    onTaken = viewModel::markTaken,
                    onSkipped = viewModel::markSkipped
                )

                1 -> MedicationsTab(
                    medications = medications,
                    onEdit = { editingDraft = it.toDraft() },
                    onDelete = { deletingMedication = it },
                    onToggleActive = viewModel::setMedicationActive
                )

                else -> HistoryTab(history = history)
            }
        }
    }

    if (editingDraft != null) {
        MedicationEditorDialog(
            initialDraft = editingDraft!!,
            onDismiss = { editingDraft = null },
            onSave = {
                viewModel.saveMedication(it)
                editingDraft = null
            }
        )
    }

    if (deletingMedication != null) {
        AlertDialog(
            onDismissRequest = { deletingMedication = null },
            confirmButton = {
                Button(onClick = {
                    viewModel.deleteMedication(deletingMedication!!.id)
                    deletingMedication = null
                }) {
                    Text("Удалить")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingMedication = null }) {
                    Text("Отмена")
                }
            },
            title = { Text("Удалить схему") },
            text = {
                Text("Препарат \"${deletingMedication!!.name}\" будет удален вместе с будущими напоминаниями.")
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TodayTab(
    intakes: List<IntakeWithMedication>,
    onTaken: (IntakeWithMedication) -> Unit,
    onSkipped: (IntakeWithMedication) -> Unit
) {
    val nowMs = System.currentTimeMillis()
    val sortedIntakes = sortTodayIntakes(intakes, nowMs)
    val pending = intakes.count { it.status == IntakeStatus.PENDING }
    val taken = intakes.count { it.status == IntakeStatus.TAKEN }
    val skipped = intakes.count { it.status == IntakeStatus.SKIPPED }
    val missed = intakes.count { it.status == IntakeStatus.MISSED }
    val requiresAttention = pending + missed

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(10.dp)
    ) {
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Сегодня", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = if (requiresAttention > 0) {
                            "Требуют внимания: $requiresAttention"
                        } else {
                            "Все приемы на сегодня обработаны"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SummaryPill("Просрочено", missed, Color(0xFFFFCDD2))
                        SummaryPill("Ожидает", pending, MaterialTheme.colorScheme.secondaryContainer)
                        SummaryPill("Принято", taken, Color(0xFFD5F8CF))
                        SummaryPill("Пропущено", skipped, Color(0xFFFFE6BF))
                    }
                }
            }
        }

        if (sortedIntakes.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "На сегодня приемы не запланированы.",
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        items(sortedIntakes, key = { it.intakeId }) { intake ->
            IntakeCard(
                item = intake,
                onTaken = onTaken,
                onSkipped = onSkipped
            )
        }
    }
}

@Composable
private fun IntakeCard(
    item: IntakeWithMedication,
    onTaken: (IntakeWithMedication) -> Unit,
    onSkipped: (IntakeWithMedication) -> Unit
) {
    val nowMs = System.currentTimeMillis()
    val zonedDateTime = Instant.ofEpochMilli(item.scheduledAt).atZone(ZoneId.systemDefault())
    val infoText = buildIntakeInfoText(item, nowMs)

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = intakeCardColor(item.status)
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = zonedDateTime.toLocalTime().format(timeFormatter),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                StatusBadge(status = item.status)
            }

            Text(
                text = item.medicationName,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            val metaText = if (item.dosage.isNotBlank()) "${item.dosage} • $infoText" else infoText
            Text(
                text = metaText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (item.notes.isNotBlank()) {
                Text(
                    text = item.notes,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (item.status == IntakeStatus.PENDING || item.status == IntakeStatus.MISSED) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onSkipped(item) }) {
                        Text("Пропустить")
                    }
                    Button(onClick = { onTaken(item) }) {
                        Icon(Icons.Default.Check, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Принято")
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryPill(label: String, value: Int, color: Color) {
    Surface(
        color = color,
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text = "$label: $value",
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelMedium
        )
    }
}

@Composable
private fun StatusBadge(status: IntakeStatus) {
    val containerColor = when (status) {
        IntakeStatus.PENDING -> MaterialTheme.colorScheme.secondaryContainer
        IntakeStatus.TAKEN -> Color(0xFFD5F8CF)
        IntakeStatus.SKIPPED -> Color(0xFFFFE6BF)
        IntakeStatus.MISSED -> Color(0xFFFFCDD2)
    }

    Surface(
        color = containerColor,
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text = when (status) {
                IntakeStatus.PENDING -> "Ожидает"
                IntakeStatus.TAKEN -> "Принято"
                IntakeStatus.SKIPPED -> "Пропущено"
                IntakeStatus.MISSED -> "Просрочено"
            },
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium
        )
    }
}

private fun sortTodayIntakes(intakes: List<IntakeWithMedication>, nowMs: Long): List<IntakeWithMedication> {
    return intakes.sortedWith { left, right ->
        val priorityDiff = intakePriority(left.status) - intakePriority(right.status)
        if (priorityDiff != 0) {
            priorityDiff
        } else {
            when (left.status) {
                IntakeStatus.TAKEN -> {
                    val leftTime = left.takenAt ?: left.scheduledAt
                    val rightTime = right.takenAt ?: right.scheduledAt
                    rightTime.compareTo(leftTime)
                }

                else -> {
                    val leftDistance = abs(left.scheduledAt - nowMs)
                    val rightDistance = abs(right.scheduledAt - nowMs)
                    val distanceDiff = leftDistance.compareTo(rightDistance)
                    if (distanceDiff != 0) distanceDiff else left.scheduledAt.compareTo(right.scheduledAt)
                }
            }
        }
    }
}

private fun intakePriority(status: IntakeStatus): Int {
    return when (status) {
        IntakeStatus.MISSED -> 0
        IntakeStatus.PENDING -> 1
        IntakeStatus.SKIPPED -> 2
        IntakeStatus.TAKEN -> 3
    }
}

private fun buildIntakeInfoText(item: IntakeWithMedication, nowMs: Long): String {
    return when (item.status) {
        IntakeStatus.MISSED -> "Просрочено на ${formatDuration(nowMs - item.scheduledAt)}"
        IntakeStatus.PENDING -> {
            val deltaMs = item.scheduledAt - nowMs
            when {
                deltaMs > 60_000L -> "Через ${formatDuration(deltaMs)}"
                deltaMs >= -60_000L -> "Сейчас время приема"
                else -> "Запланировано ${formatDuration(-deltaMs)} назад"
            }
        }

        IntakeStatus.SKIPPED -> "Отмечено как пропущено"
        IntakeStatus.TAKEN -> {
            val takenAt = item.takenAt ?: return "Отмечено как принято"
            val takenTime = Instant.ofEpochMilli(takenAt)
                .atZone(ZoneId.systemDefault())
                .toLocalTime()
                .format(timeFormatter)
            "Принято в $takenTime"
        }
    }
}

private fun formatDuration(durationMs: Long): String {
    val totalMinutes = (durationMs / 60_000L).coerceAtLeast(0L)
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return when {
        hours > 0 && minutes > 0 -> "${hours}ч ${minutes}м"
        hours > 0 -> "${hours}ч"
        else -> "${minutes}м"
    }
}

@Composable
private fun intakeCardColor(status: IntakeStatus): Color {
    return when (status) {
        IntakeStatus.MISSED -> Color(0xFFFFF4F4)
        IntakeStatus.PENDING -> MaterialTheme.colorScheme.surfaceContainerLow
        IntakeStatus.SKIPPED -> Color(0xFFFFFAF0)
        IntakeStatus.TAKEN -> Color(0xFFF4FBF1)
    }
}

@Composable
private fun MedicationsTab(
    medications: List<MedicationEntity>,
    onEdit: (MedicationEntity) -> Unit,
    onDelete: (MedicationEntity) -> Unit,
    onToggleActive: (Long, Boolean) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(8.dp)
    ) {
        if (medications.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Добавьте первую схему приема через кнопку +",
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }

        items(medications, key = { it.id }) { medication ->
            MedicationCard(
                medication = medication,
                onEdit = onEdit,
                onDelete = onDelete,
                onToggleActive = onToggleActive
            )
        }
    }
}

@Composable
private fun MedicationCard(
    medication: MedicationEntity,
    onEdit: (MedicationEntity) -> Unit,
    onDelete: (MedicationEntity) -> Unit,
    onToggleActive: (Long, Boolean) -> Unit
) {
    val days = decodeWeekDays(medication.weekDaysMask)
    val times = decodeTimes(medication.timesCsv)
    val timesText = times.joinToString(", ") { it.format(timeFormatter) }
    val scheduleSummary = buildString {
        append(timesText)
        append(" • ")
        append(formatDays(days))
        append(" • ")
        append(formatPeriodShort(medication.startEpochDay, medication.endEpochDay))
    }

    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = medication.name,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (medication.dosage.isNotBlank()) {
                        Text(
                            text = medication.dosage,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onEdit(medication) }) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Изменить схему",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = { onDelete(medication) }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Удалить схему",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Switch(
                        checked = medication.isActive,
                        onCheckedChange = { checked -> onToggleActive(medication.id, checked) }
                    )
                }
            }

            Text(
                text = scheduleSummary,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (medication.notes.isNotBlank()) {
                Text(
                    text = medication.notes,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun HistoryTab(history: List<IntakeWithMedication>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp)
    ) {
        if (history.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "История пока пуста.",
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }

        items(history, key = { it.intakeId }) { item ->
            val dateTime = Instant.ofEpochMilli(item.scheduledAt).atZone(ZoneId.systemDefault())
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.medicationName, fontWeight = FontWeight.SemiBold)
                        Text(
                            "${dateTime.toLocalDate().format(dateFormatter)} ${dateTime.toLocalTime().format(timeFormatter)}",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    StatusBadge(status = item.status)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MedicationEditorDialog(
    initialDraft: MedicationDraft,
    onDismiss: () -> Unit,
    onSave: (MedicationDraft) -> Unit
) {
    val context = LocalContext.current

    var name by remember(initialDraft.id) { mutableStateOf(initialDraft.name) }
    var dosage by remember(initialDraft.id) { mutableStateOf(initialDraft.dosage) }
    var notes by remember(initialDraft.id) { mutableStateOf(initialDraft.notes) }
    var startDate by remember(initialDraft.id) { mutableStateOf(initialDraft.startDate) }
    var hasEndDate by remember(initialDraft.id) { mutableStateOf(initialDraft.endDate != null) }
    var endDate by remember(initialDraft.id) {
        mutableStateOf(initialDraft.endDate ?: initialDraft.startDate.plusMonths(1))
    }
    var selectedDays by remember(initialDraft.id) { mutableStateOf(initialDraft.weekDays) }
    var times by remember(initialDraft.id) { mutableStateOf(initialDraft.times.distinct().sorted()) }
    var isActive by remember(initialDraft.id) { mutableStateOf(initialDraft.isActive) }
    var errorText by remember(initialDraft.id) { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.94f),
            shape = MaterialTheme.shapes.extraLarge
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Text(
                    text = if (initialDraft.id == null) "Новая схема" else "Редактирование схемы",
                    style = MaterialTheme.typography.headlineSmall
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            errorText = null
                        },
                        label = { Text("Препарат") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = dosage,
                        onValueChange = { dosage = it },
                        label = { Text("Дозировка") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Примечание") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 3
                    )

                    Text("Период приема", style = MaterialTheme.typography.titleSmall)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                showDatePicker(context, startDate) { picked ->
                                    startDate = picked
                                    if (endDate.isBefore(startDate)) {
                                        endDate = startDate
                                    }
                                }
                            }
                        ) {
                            Text("Старт: ${startDate.format(dateFormatter)}")
                        }

                        OutlinedButton(
                            onClick = {
                                hasEndDate = !hasEndDate
                                if (hasEndDate && endDate.isBefore(startDate)) {
                                    endDate = startDate
                                }
                            }
                        ) {
                            Text(if (hasEndDate) "Есть окончание" else "Без окончания")
                        }

                        if (hasEndDate) {
                            OutlinedButton(
                                onClick = {
                                    showDatePicker(context, endDate, minDate = startDate) { picked ->
                                        endDate = picked
                                    }
                                }
                            ) {
                                Text("До: ${endDate.format(dateFormatter)}")
                            }
                        }
                    }

                    Text("Быстрый выбор дней", style = MaterialTheme.typography.titleSmall)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AssistChip(
                            onClick = { selectedDays = DayOfWeek.entries.toSet() },
                            label = { Text("Каждый день") }
                        )
                        AssistChip(
                            onClick = {
                                selectedDays = setOf(
                                    DayOfWeek.MONDAY,
                                    DayOfWeek.TUESDAY,
                                    DayOfWeek.WEDNESDAY,
                                    DayOfWeek.THURSDAY,
                                    DayOfWeek.FRIDAY
                                )
                            },
                            label = { Text("Будни") }
                        )
                        AssistChip(
                            onClick = {
                                selectedDays = setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY)
                            },
                            label = { Text("Выходные") }
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DayOfWeek.entries.forEach { day ->
                            FilterChip(
                                selected = selectedDays.contains(day),
                                onClick = {
                                    selectedDays = selectedDays.toMutableSet().apply {
                                        if (contains(day)) remove(day) else add(day)
                                    }
                                },
                                label = { Text(dayLabel(day)) }
                            )
                        }
                    }

                    Text("Время приема", style = MaterialTheme.typography.titleSmall)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        times.forEach { time ->
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = MaterialTheme.shapes.small
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(time.format(timeFormatter))
                                    IconButton(onClick = { times = times.filterNot { it == time } }) {
                                        Icon(Icons.Default.Close, contentDescription = "Удалить время")
                                    }
                                }
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            val initial = times.lastOrNull() ?: LocalTime.of(9, 0)
                            showTimePicker(context, initial) { picked ->
                                times = (times + picked).distinct().sorted()
                            }
                        }
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Добавить время")
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Switch(
                            checked = isActive,
                            onCheckedChange = { isActive = it }
                        )
                        Text("Схема активна")
                    }

                    if (errorText != null) {
                        Text(errorText!!, color = MaterialTheme.colorScheme.error)
                    }
                }

                HorizontalDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Отмена")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            when {
                                name.isBlank() -> errorText = "Введите название препарата"
                                selectedDays.isEmpty() -> errorText = "Выберите дни приема"
                                times.isEmpty() -> errorText = "Добавьте хотя бы одно время"
                                hasEndDate && endDate.isBefore(startDate) -> {
                                    errorText = "Дата окончания не может быть раньше старта"
                                }

                                else -> {
                                    onSave(
                                        MedicationDraft(
                                            id = initialDraft.id,
                                            name = name,
                                            dosage = dosage,
                                            notes = notes,
                                            startDate = startDate,
                                            endDate = if (hasEndDate) endDate else null,
                                            weekDays = selectedDays,
                                            times = times,
                                            isActive = isActive
                                        )
                                    )
                                }
                            }
                        }
                    ) {
                        Text("Сохранить")
                    }
                }
            }
        }
    }
}

private fun showDatePicker(
    context: Context,
    initial: LocalDate,
    minDate: LocalDate? = null,
    onPicked: (LocalDate) -> Unit
) {
    val picker = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            onPicked(LocalDate.of(year, month + 1, dayOfMonth))
        },
        initial.year,
        initial.monthValue - 1,
        initial.dayOfMonth
    )

    minDate?.let {
        picker.datePicker.minDate = it
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    }

    picker.show()
}

private fun showTimePicker(
    context: Context,
    initial: LocalTime,
    onPicked: (LocalTime) -> Unit
) {
    TimePickerDialog(
        context,
        { _, hourOfDay, minute -> onPicked(LocalTime.of(hourOfDay, minute)) },
        initial.hour,
        initial.minute,
        true
    ).show()
}

private fun dayLabel(day: DayOfWeek): String {
    return when (day) {
        DayOfWeek.MONDAY -> "Пн"
        DayOfWeek.TUESDAY -> "Вт"
        DayOfWeek.WEDNESDAY -> "Ср"
        DayOfWeek.THURSDAY -> "Чт"
        DayOfWeek.FRIDAY -> "Пт"
        DayOfWeek.SATURDAY -> "Сб"
        DayOfWeek.SUNDAY -> "Вс"
    }
}

private fun formatDays(days: Set<DayOfWeek>): String {
    if (days.size == 7) return "каждый день"

    return DayOfWeek.entries
        .filter { days.contains(it) }
        .joinToString(", ") { dayLabel(it) }
}

private fun formatPeriodShort(startEpochDay: Long, endEpochDay: Long?): String {
    val start = LocalDate.ofEpochDay(startEpochDay).format(dateFormatter)
    val end = endEpochDay?.let { LocalDate.ofEpochDay(it).format(dateFormatter) }
    return if (end == null) "с $start" else "$start-$end"
}
