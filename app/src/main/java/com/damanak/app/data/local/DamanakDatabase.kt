package com.damanak.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.damanak.app.data.local.dao.UserDao
import com.damanak.app.data.local.dao.StoreDao
import com.damanak.app.data.local.dao.WarrantyDao
import com.damanak.app.data.local.dao.ServiceVisitDao
import com.damanak.app.data.local.entity.User
import com.damanak.app.data.local.entity.Store
import com.damanak.app.data.local.entity.Warranty
import com.damanak.app.data.local.entity.ServiceVisit

@Database(
    entities = [User::class, Store::class, Warranty::class, ServiceVisit::class],
    version = 1,
    exportSchema = false
)
abstract class DamanakDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun storeDao(): StoreDao
    abstract fun warrantyDao(): WarrantyDao
    abstract fun serviceVisitDao(): ServiceVisitDao

    companion object {
        @Volatile private var INSTANCE: DamanakDatabase? = null

        fun getDatabase(context: Context): DamanakDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    DamanakDatabase::class.java,
                    "damanak.db"
                )
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
