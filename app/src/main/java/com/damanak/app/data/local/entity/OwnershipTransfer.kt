package com.damanak.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "OwnershipTransfer",
    foreignKeys = [
        ForeignKey(
            entity = Warranty::class,
            parentColumns = ["warrantyId"],
            childColumns = ["warrantyId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = User::class,
            parentColumns = ["userId"],
            childColumns = ["fromUserId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["warrantyId"]),
        Index(value = ["fromUserId"]),
        Index(value = ["transferCode"], unique = true)
    ]
)
data class OwnershipTransfer(
    @PrimaryKey(autoGenerate = true)
    val transferId: Long = 0,
    val warrantyId: Long,
    val fromUserId: String,
    val toUserId: String? = null,
    val transferCode: String,
    val status: TransferStatus = TransferStatus.PENDING,
    val createdAt: Long,
    val expiresAt: Long
)
