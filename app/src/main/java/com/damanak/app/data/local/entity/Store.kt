package com.damanak.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "Store",
    indices = [Index(value = ["name"], unique = true)]
)
data class Store(
    @PrimaryKey(autoGenerate = true)
    val storeId: Long = 0,
    val name: String,
    val phone: String? = null,
    val city: String? = null
)

