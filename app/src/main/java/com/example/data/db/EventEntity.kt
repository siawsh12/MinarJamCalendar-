package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_events")
data class EventEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String = "",
    val gregorianDateIso: String, // YYYY-MM-DD
    val category: String = "NOTE", // NOTE, EVENT, REMINDER, HOLIDAY
    val isHoliday: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
