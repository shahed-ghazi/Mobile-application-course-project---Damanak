package com.damanak.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "MaintenanceTask",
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
data class MaintenanceTask(
    @PrimaryKey(autoGenerate = true)
    val taskId: Long = 0,
    val warrantyId: Long,
    val title: String,
    val intervalDays: Int,
    val nextDueDate: Long
)
