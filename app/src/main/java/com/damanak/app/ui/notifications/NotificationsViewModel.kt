package com.damanak.app.ui.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.damanak.app.data.local.DamanakDatabase
import com.damanak.app.data.local.entity.ReminderType
import com.damanak.app.data.repository.ReminderRepository
import com.damanak.app.data.repository.WarrantyRepository
import com.damanak.app.data.session.SessionManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

enum class NotificationKind { EXPIRING, EXPIRED, SAVED, INFO }

data class NotificationItem(
    val id: Long,
    val warrantyId: Long,
    val productName: String,
    val message: String,
    val kind: NotificationKind,
    val isRead: Boolean,
    val dateMillis: Long
)

data class NotificationsUiState(
    val today: List<NotificationItem> = emptyList(),
    val thisWeek: List<NotificationItem> = emptyList(),
    val older: List<NotificationItem> = emptyList(),
    val unreadCount: Int = 0
)

class NotificationsViewModel(
    private val warrantyRepository: WarrantyRepository,
    private val reminderRepository: ReminderRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val userId = sessionManager.getUserId() ?: ""

    val uiState: StateFlow<NotificationsUiState> = combine(
        reminderRepository.getAll(),
        warrantyRepository.getAll(userId)
    ) { reminders, warranties ->
        val now = System.currentTimeMillis()
        val todayZone = LocalDate.now()
        val warrantyMap = warranties.associateBy { it.warrantyId }

        val notificationItems = reminders
            .filter { it.triggerDate <= now }
            .map { reminder ->
                val warranty = reminder.warrantyId?.let { warrantyMap[it] }
                val productName = warranty?.productName ?: "منتج"
                val expiryDate = warranty?.expiryDate ?: 0L

                val (kind, message) = when (reminder.type) {
                    ReminderType.EXPIRY -> {
                        if (expiryDate > 0 && expiryDate < now) {
                            NotificationKind.EXPIRED to "انتهى الضمان"
                        } else {
                            val expiryLocalDate = Instant.ofEpochMilli(expiryDate)
                                .atZone(ZoneId.systemDefault())
                                .toLocalDate()
                            val daysLeft = ChronoUnit.DAYS.between(todayZone, expiryLocalDate).coerceAtLeast(0)
                            NotificationKind.EXPIRING to "ينتهي الضمان خلال $daysLeft يومًا"
                        }
                    }
                    ReminderType.MAINTENANCE -> {
                        NotificationKind.INFO to "تذكير صيانة وقائية"
                    }
                }

                NotificationItem(
                    id = reminder.reminderId,
                    warrantyId = reminder.warrantyId ?: 0L,
                    productName = productName,
                    message = message,
                    kind = kind,
                    isRead = reminder.isRead,
                    dateMillis = reminder.triggerDate
                )
            }

        buildUiState(notificationItems)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = NotificationsUiState()
    )

    fun onNotificationClick(id: Long) {
        viewModelScope.launch {
            reminderRepository.markRead(id)
        }
    }

    private fun buildUiState(items: List<NotificationItem>): NotificationsUiState {
        val todayZone = LocalDate.now()
        val todayItems = mutableListOf<NotificationItem>()
        val thisWeekItems = mutableListOf<NotificationItem>()
        val olderItems = mutableListOf<NotificationItem>()

        items.forEach { item ->
            val itemDate = Instant.ofEpochMilli(item.dateMillis)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
            val diffDays = ChronoUnit.DAYS.between(itemDate, todayZone)

            when {
                diffDays <= 0 -> todayItems.add(item)
                diffDays in 1..6 -> thisWeekItems.add(item)
                else -> olderItems.add(item)
            }
        }

        val unread = items.count { !it.isRead }

        return NotificationsUiState(
            today = todayItems,
            thisWeek = thisWeekItems,
            older = olderItems,
            unreadCount = unread
        )
    }

    companion object {
        fun factory(): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]!!
                val db = DamanakDatabase.getDatabase(app)
                NotificationsViewModel(
                    WarrantyRepository(db.warrantyDao()),
                    ReminderRepository(db.reminderDao()),
                    SessionManager(app)
                )
            }
        }
    }
}
