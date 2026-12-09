package com.damanak.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "User", indices = [Index(value = ["email"], unique = true)])
data class User(
    @PrimaryKey
    val userId: String,
    val fullName: String,
    val email: String,
    val passwordHash: String,
    val language: String = "ar",
    val lastSyncAt: Long? = null
)
