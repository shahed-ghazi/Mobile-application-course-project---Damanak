package com.damanak.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "Reminder",
    foreignKeys = [
        ForeignKey(
            entity = Warranty::class,
            parentColumns = ["warrantyId"],
            childColumns = ["warrantyId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = MaintenanceTask::class,
            parentColumns = ["taskId"],
            childColumns = ["taskId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["warrantyId"]),
        Index(value = ["taskId"])
    ]
)
data class Reminder(
    @PrimaryKey(autoGenerate = true)
    val reminderId: Long = 0,
    val type: ReminderType,
    val warrantyId: Long? = null,
    val taskId: Long? = null,
    val triggerDate: Long,
    val isRead: Boolean = false
)
