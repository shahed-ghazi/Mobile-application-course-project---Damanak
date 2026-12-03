package com.damanak.app.ui.notifications

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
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

class NotificationsViewModel : ViewModel() {
    // TODO: replace sample data with ReminderRepository when the Reminder Room table is merged
    private val allNotifications = MutableStateFlow(createSampleNotifications())

    private val _uiState = MutableStateFlow(buildUiState(allNotifications.value))
    val uiState: StateFlow<NotificationsUiState> = _uiState.asStateFlow()

    fun onNotificationClick(id: Long) {
        allNotifications.update { items ->
            items.map { item ->
                if (item.id == id) item.copy(isRead = true) else item
            }
        }
        _uiState.value = buildUiState(allNotifications.value)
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

    private companion object {
        fun createSampleNotifications(): List<NotificationItem> {
            val now = System.currentTimeMillis()
            val oneDayMillis = 24 * 60 * 60 * 1000L

            return listOf(
                NotificationItem(
                    id = 1L,
                    warrantyId = 1L,
                    productName = "غسالة LG",
                    message = "ينتهي الضمان خلال 18 يومًا",
                    kind = NotificationKind.EXPIRING,
                    isRead = false,
                    dateMillis = now
                ),
                NotificationItem(
                    id = 2L,
                    warrantyId = 2L,
                    productName = "شاشة سامسونج",
                    message = "انتهى الضمان يوم أمس",
                    kind = NotificationKind.EXPIRED,
                    isRead = false,
                    dateMillis = now - oneDayMillis
                ),
                NotificationItem(
                    id = 3L,
                    warrantyId = 3L,
                    productName = "لابتوب ديل XPS",
                    message = "تم حفظ الضمان بنجاح",
                    kind = NotificationKind.SAVED,
                    isRead = true,
                    dateMillis = now - (3 * oneDayMillis)
                ),
                NotificationItem(
                    id = 4L,
                    warrantyId = 4L,
                    productName = "آيفون 15 برو",
                    message = "متبقي 11 شهرًا على انتهاء الضمان",
                    kind = NotificationKind.INFO,
                    isRead = true,
                    dateMillis = now - (10 * oneDayMillis)
                )
            )
        }
    }
}
