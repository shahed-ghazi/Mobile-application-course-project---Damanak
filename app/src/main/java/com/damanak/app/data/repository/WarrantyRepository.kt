package com.damanak.app.data.repository

import com.damanak.app.data.local.dao.WarrantyDao
import com.damanak.app.data.local.entity.Warranty
import kotlinx.coroutines.flow.Flow

class WarrantyRepository(private val warrantyDao: WarrantyDao) {

    fun getAll(userId: String): Flow<List<Warranty>> =
        warrantyDao.getAll(userId)

    fun getById(warrantyId: Long): Flow<Warranty?> =
        warrantyDao.getById(warrantyId)

    fun countActive(userId: String, now: Long): Flow<Int> =
        warrantyDao.countActive(userId, now)

    fun countExpired(userId: String, now: Long): Flow<Int> =
        warrantyDao.countExpired(userId, now)

    suspend fun insert(warranty: Warranty): Long =
        warrantyDao.insert(warranty)

    suspend fun update(warranty: Warranty) =
        warrantyDao.update(warranty)

    suspend fun delete(warranty: Warranty) =
        warrantyDao.delete(warranty)
}
