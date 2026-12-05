package com.damanak.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.damanak.app.data.local.entity.Reminder
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderDao {

    @Query("SELECT * FROM Reminder ORDER BY triggerDate DESC")
    fun getAll(): Flow<List<Reminder>>

    @Query("SELECT COUNT(*) FROM Reminder WHERE isRead = 0")
    fun getUnreadCount(): Flow<Int>

    @Insert
    suspend fun insert(reminder: Reminder): Long

    @Query("UPDATE Reminder SET isRead = 1 WHERE reminderId = :reminderId")
    suspend fun markRead(reminderId: Long)

    @Delete
    suspend fun delete(reminder: Reminder)
}
