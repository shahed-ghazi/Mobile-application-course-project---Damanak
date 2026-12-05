package com.damanak.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.damanak.app.data.local.entity.Warranty
import kotlinx.coroutines.flow.Flow

@Dao
interface WarrantyDao {

    @Query("SELECT * FROM Warranty WHERE userId = :userId ORDER BY expiryDate")
    fun getAll(userId: String): Flow<List<Warranty>>

    @Query("SELECT * FROM Warranty WHERE warrantyId = :warrantyId")
    fun getById(warrantyId: Long): Flow<Warranty?>

    @Query("SELECT COUNT(*) FROM Warranty WHERE userId = :userId AND expiryDate >= :now")
    fun countActive(userId: String, now: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM Warranty WHERE userId = :userId AND expiryDate < :now")
    fun countExpired(userId: String, now: Long): Flow<Int>

    @Insert
    suspend fun insert(warranty: Warranty): Long

    @Update
    suspend fun update(warranty: Warranty)

    @Delete
    suspend fun delete(warranty: Warranty)
}
