package com.damanak.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.damanak.app.data.local.entity.Store
import kotlinx.coroutines.flow.Flow

@Dao
interface StoreDao {

    @Query("SELECT * FROM Store ORDER BY name")
    fun getAll(): Flow<List<Store>>

    @Query("SELECT * FROM Store WHERE name = :name LIMIT 1")
    suspend fun findByName(name: String): Store?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(store: Store): Long

    @Update
    suspend fun update(store: Store)
}


