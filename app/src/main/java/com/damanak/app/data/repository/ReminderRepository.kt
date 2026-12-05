package com.damanak.app.data.repository

import com.damanak.app.data.local.dao.ReminderDao
import com.damanak.app.data.local.entity.Reminder
import kotlinx.coroutines.flow.Flow

class ReminderRepository(private val reminderDao: ReminderDao) {

    fun getAll(): Flow<List<Reminder>> =
        reminderDao.getAll()

    fun getUnreadCount(): Flow<Int> =
        reminderDao.getUnreadCount()

    suspend fun insert(reminder: Reminder): Long =
        reminderDao.insert(reminder)

    suspend fun markRead(reminderId: Long) =
        reminderDao.markRead(reminderId)

    suspend fun delete(reminder: Reminder) =
        reminderDao.delete(reminder)
}
