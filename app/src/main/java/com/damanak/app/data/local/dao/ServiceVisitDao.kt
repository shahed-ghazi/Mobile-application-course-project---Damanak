package com.damanak.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.damanak.app.data.local.entity.ServiceVisit
import kotlinx.coroutines.flow.Flow

@Dao
interface ServiceVisitDao {

    @Query("SELECT * FROM ServiceVisit WHERE warrantyId = :warrantyId ORDER BY visitDate DESC")
    fun getForWarranty(warrantyId: Long): Flow<List<ServiceVisit>>

    @Insert
    suspend fun insert(visit: ServiceVisit): Long

    @Update
    suspend fun update(visit: ServiceVisit)

    @Delete
    suspend fun delete(visit: ServiceVisit)
}
