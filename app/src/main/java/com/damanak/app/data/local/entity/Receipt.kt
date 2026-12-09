package com.damanak.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "Receipt",
    foreignKeys = [
        ForeignKey(
            entity = Warranty::class,
            parentColumns = ["warrantyId"],
            childColumns = ["warrantyId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["warrantyId"])]
)
data class Receipt(
    @PrimaryKey(autoGenerate = true)
    val receiptId: Long = 0,
    val warrantyId: Long,
    val imageUri: String,
    val remoteUrl: String? = null,
    val ocrText: String? = null,
    val totalAmount: Double? = null
)