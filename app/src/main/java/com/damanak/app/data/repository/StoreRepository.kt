package com.damanak.app.data.repository

import com.damanak.app.data.local.dao.StoreDao
import com.damanak.app.data.local.entity.Store
import kotlinx.coroutines.flow.Flow

class StoreRepository(private val storeDao: StoreDao) {

    fun getAll(): Flow<List<Store>> =
        storeDao.getAll()

    suspend fun findByName(name: String): Store? =
        storeDao.findByName(name)

    suspend fun insert(store: Store): Long =
        storeDao.insert(store)

    suspend fun update(store: Store) =
        storeDao.update(store)
}

