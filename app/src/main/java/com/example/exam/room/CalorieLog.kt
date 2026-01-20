package com.example.exam.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "calorie_logs")
data class CalorieLog(
    @PrimaryKey(autoGenerate = true)
    val localId: Int = 0,
    val serverId: Int? = null,

    val date: String,
    val amount: Double,
    val type: String,
    val category: String,
    val description: String
)
