package com.damanak.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.damanak.app.data.local.entity.OwnershipTransfer
import com.damanak.app.data.local.entity.TransferStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface OwnershipTransferDao {

    @Query("SELECT * FROM OwnershipTransfer WHERE warrantyId = :warrantyId ORDER BY createdAt DESC")
    fun getForWarranty(warrantyId: Long): Flow<List<OwnershipTransfer>>

    @Query("SELECT * FROM OwnershipTransfer WHERE transferCode = :code LIMIT 1")
    suspend fun findByCode(code: String): OwnershipTransfer?

    @Insert
    suspend fun insert(transfer: OwnershipTransfer): Long

    @Query("UPDATE OwnershipTransfer SET status = :status, toUserId = :toUserId WHERE transferId = :transferId")
    suspend fun updateStatus(transferId: Long, status: TransferStatus, toUserId: String?)
}
