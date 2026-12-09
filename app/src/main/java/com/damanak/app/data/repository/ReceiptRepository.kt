package com.damanak.app.data.repository

import com.damanak.app.data.local.dao.ReceiptDao
import com.damanak.app.data.local.entity.Receipt
import kotlinx.coroutines.flow.Flow

class ReceiptRepository(private val receiptDao: ReceiptDao) {

    fun getForWarranty(warrantyId: Long): Flow<List<Receipt>> =
        receiptDao.getForWarranty(warrantyId)

    suspend fun insert(receipt: Receipt): Long =
        receiptDao.insert(receipt)

    suspend fun update(receipt: Receipt) =
        receiptDao.update(receipt)

    suspend fun delete(receipt: Receipt) =
        receiptDao.delete(receipt)
}