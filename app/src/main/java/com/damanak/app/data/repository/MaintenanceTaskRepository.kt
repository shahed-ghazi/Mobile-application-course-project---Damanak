package com.damanak.app.data.repository

import com.damanak.app.data.local.dao.MaintenanceTaskDao
import com.damanak.app.data.local.entity.MaintenanceTask
import kotlinx.coroutines.flow.Flow

class MaintenanceTaskRepository(private val maintenanceTaskDao: MaintenanceTaskDao) {

    fun getForWarranty(warrantyId: Long): Flow<List<MaintenanceTask>> =
        maintenanceTaskDao.getForWarranty(warrantyId)

    fun getById(taskId: Long): Flow<MaintenanceTask?> =
        maintenanceTaskDao.getById(taskId)

    suspend fun insert(task: MaintenanceTask): Long =
        maintenanceTaskDao.insert(task)

    suspend fun update(task: MaintenanceTask) =
        maintenanceTaskDao.update(task)

    suspend fun delete(task: MaintenanceTask) =
        maintenanceTaskDao.delete(task)
}
