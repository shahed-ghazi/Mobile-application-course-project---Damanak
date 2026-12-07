package com.damanak.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "ServiceVisit",
    foreignKeys = [
        ForeignKey(
            entity = Warranty::class,
            parentColumns = ["warrantyId"],
            childColumns = ["warrantyId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["warrantyId"])
    ]
)
data class ServiceVisit(
    @PrimaryKey(autoGenerate = true)
    val visitId: Long = 0,
    val warrantyId: Long,
    val visitDate: Long,
    val description: String,
    val isCovered: Boolean,
    val cost: Double? = null
)
