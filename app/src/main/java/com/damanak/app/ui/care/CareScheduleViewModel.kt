package com.damanak.app.ui.care

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.damanak.app.R
import com.damanak.app.data.local.DamanakDatabase
import com.damanak.app.data.local.entity.MaintenanceTask
import com.damanak.app.data.local.entity.Reminder
import com.damanak.app.data.local.entity.ReminderType
import com.damanak.app.data.repository.MaintenanceTaskRepository
import com.damanak.app.data.repository.ReminderRepository
import com.damanak.app.data.repository.WarrantyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class CareInterval(val months: Int, val labelResId: Int) {
    THREE_MONTHS(3, R.string.care_interval_3_months),
    SIX_MONTHS(6, R.string.care_interval_6_months)
}

data class CareScheduleUiState(
    val deviceName: String = "",
    val careTask: String = "",
    val selectedInterval: CareInterval = CareInterval.THREE_MONTHS,
    val isDropdownExpanded: Boolean = false,
    val alertsEnabled: Boolean = true,
    val nextReminderDate: String = "",
    val existingTask: MaintenanceTask? = null
)

class CareScheduleViewModel(
    private val warrantyId: Long,
    private val warrantyRepository: WarrantyRepository,
    private val maintenanceTaskRepository: MaintenanceTaskRepository,
    private val reminderRepository: ReminderRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CareScheduleUiState())
    val uiState: StateFlow<CareScheduleUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            val warranty = warrantyRepository.getById(warrantyId).firstOrNull()
            val deviceName = warranty?.productName ?: ""

            val tasks = maintenanceTaskRepository.getForWarranty(warrantyId).firstOrNull() ?: emptyList()
            val existingTask = tasks.firstOrNull()

            if (existingTask != null) {
                val interval = if (existingTask.intervalDays >= 180) CareInterval.SIX_MONTHS else CareInterval.THREE_MONTHS
                _uiState.update { currentState ->
                    currentState.copy(
                        deviceName = deviceName,
                        careTask = existingTask.title,
                        selectedInterval = interval,
                        nextReminderDate = formatDate(existingTask.nextDueDate),
                        existingTask = existingTask
                    )
                }
            } else {
                val defaultInterval = CareInterval.THREE_MONTHS
                _uiState.update { currentState ->
                    currentState.copy(
                        deviceName = deviceName,
                        selectedInterval = defaultInterval,
                        nextReminderDate = calculateNextReminderDate(defaultInterval)
                    )
                }
            }
        }
    }

    fun onCareTaskChange(newTask: String) {
        _uiState.update { currentState ->
            currentState.copy(careTask = newTask)
        }
    }

    fun toggleDropdown() {
        _uiState.update { currentState ->
            currentState.copy(isDropdownExpanded = !currentState.isDropdownExpanded)
        }
    }

    fun selectInterval(interval: CareInterval) {
        _uiState.update { currentState ->
            currentState.copy(
                selectedInterval = interval,
                isDropdownExpanded = false,
                nextReminderDate = calculateNextReminderDate(interval)
            )
        }
    }

    fun setAlertsEnabled(enabled: Boolean) {
        _uiState.update { currentState ->
            currentState.copy(alertsEnabled = enabled)
        }
    }

    fun save(onSaved: () -> Unit) {
        val state = _uiState.value
        if (state.careTask.isBlank()) return

        viewModelScope.launch {
            val intervalDays = state.selectedInterval.months * 30
            val nextDueDate = System.currentTimeMillis() + (intervalDays * 86_400_000L)
            val taskId = if (state.existingTask != null) {
                val updated = state.existingTask.copy(
                    title = state.careTask.trim(),
                    intervalDays = intervalDays,
                    nextDueDate = nextDueDate
                )
                maintenanceTaskRepository.update(updated)
                updated.taskId
            } else {
                maintenanceTaskRepository.insert(
                    MaintenanceTask(
                        warrantyId = warrantyId,
                        title = state.careTask.trim(),
                        intervalDays = intervalDays,
                        nextDueDate = nextDueDate
                    )
                )
            }

            if (state.alertsEnabled) {
                reminderRepository.insert(
                    Reminder(
                        type = ReminderType.MAINTENANCE,
                        warrantyId = warrantyId,
                        taskId = taskId,
                        triggerDate = nextDueDate
                    )
                )
            }

            onSaved()
        }
    }

    private fun calculateNextReminderDate(interval: CareInterval): String {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, interval.months * 30)
        val arabicLocale = Locale.forLanguageTag("ar")
        val formatter = SimpleDateFormat("d MMMM yyyy", arabicLocale)
        return formatter.format(calendar.time)
    }

    private fun formatDate(timeMs: Long): String {
        val arabicLocale = Locale.forLanguageTag("ar")
        val formatter = SimpleDateFormat("d MMMM yyyy", arabicLocale)
        return formatter.format(Date(timeMs))
    }

    companion object {
        fun factory(productId: String): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]!!
                val db = DamanakDatabase.getDatabase(app)
                CareScheduleViewModel(
                    warrantyId = productId.toLongOrNull() ?: 0L,
                    warrantyRepository = WarrantyRepository(db.warrantyDao()),
                    maintenanceTaskRepository = MaintenanceTaskRepository(db.maintenanceTaskDao()),
                    reminderRepository = ReminderRepository(db.reminderDao())
                )
            }
        }
    }
}
