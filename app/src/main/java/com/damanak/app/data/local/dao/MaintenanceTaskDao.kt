package com.damanak.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.damanak.app.data.local.entity.MaintenanceTask
import kotlinx.coroutines.flow.Flow

@Dao
interface MaintenanceTaskDao {

    @Query("SELECT * FROM MaintenanceTask WHERE warrantyId = :warrantyId ORDER BY nextDueDate")
    fun getForWarranty(warrantyId: Long): Flow<List<MaintenanceTask>>

    @Query("SELECT * FROM MaintenanceTask WHERE taskId = :taskId")
    fun getById(taskId: Long): Flow<MaintenanceTask?>

    @Insert
    suspend fun insert(task: MaintenanceTask): Long

    @Update
    suspend fun update(task: MaintenanceTask)

    @Delete
    suspend fun delete(task: MaintenanceTask)
}
