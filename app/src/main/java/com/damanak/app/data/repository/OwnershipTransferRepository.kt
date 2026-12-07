package com.damanak.app.data.repository

import com.damanak.app.data.local.dao.OwnershipTransferDao
import com.damanak.app.data.local.entity.OwnershipTransfer
import com.damanak.app.data.local.entity.TransferStatus
import kotlinx.coroutines.flow.Flow

class OwnershipTransferRepository(private val ownershipTransferDao: OwnershipTransferDao) {

    fun getForWarranty(warrantyId: Long): Flow<List<OwnershipTransfer>> =
        ownershipTransferDao.getForWarranty(warrantyId)

    suspend fun findByCode(code: String): OwnershipTransfer? =
        ownershipTransferDao.findByCode(code)

    suspend fun insert(transfer: OwnershipTransfer): Long =
        ownershipTransferDao.insert(transfer)

    suspend fun updateStatus(transferId: Long, status: TransferStatus, toUserId: String?) =
        ownershipTransferDao.updateStatus(transferId, status, toUserId)
}
