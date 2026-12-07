package com.damanak.app.data.repository

import com.damanak.app.data.local.dao.ServiceVisitDao
import com.damanak.app.data.local.entity.ServiceVisit
import kotlinx.coroutines.flow.Flow

class ServiceVisitRepository(private val serviceVisitDao: ServiceVisitDao) {

    fun getForWarranty(warrantyId: Long): Flow<List<ServiceVisit>> =
        serviceVisitDao.getForWarranty(warrantyId)

    suspend fun insert(visit: ServiceVisit): Long =
        serviceVisitDao.insert(visit)

    suspend fun update(visit: ServiceVisit) =
        serviceVisitDao.update(visit)

    suspend fun delete(visit: ServiceVisit) =
        serviceVisitDao.delete(visit)
}
