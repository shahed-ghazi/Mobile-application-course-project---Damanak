package com.damanak.app.data.local.dao

import androidx.room.*
import com.damanak.app.data.local.entity.Receipt
import kotlinx.coroutines.flow.Flow

@Dao
interface ReceiptDao {

    @Query("SELECT * FROM Receipt WHERE warrantyId = :warrantyId")
    fun getForWarranty(warrantyId: Long): Flow<List<Receipt>>

    @Insert
    suspend fun insert(receipt: Receipt): Long

    @Update
    suspend fun update(receipt: Receipt)

    @Delete
    suspend fun delete(receipt: Receipt)
}