package com.damanak.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "Warranty",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["userId"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Store::class,
            parentColumns = ["storeId"],
            childColumns = ["storeId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["userId"]),
        Index(value = ["storeId"])
    ]
)
data class Warranty(
    @PrimaryKey(autoGenerate = true)
    val warrantyId: Long = 0,
    val storeId: Long? = null,
    val userId: String,
    val productName: String,
    val category: String,
    val serialNumber: String? = null,
    val purchaseDate: Long,
    val expiryDate: Long,
    val price: Double? = null,
    val reminderEnabled: Boolean = true,
    val isSynced: Boolean = false
)
