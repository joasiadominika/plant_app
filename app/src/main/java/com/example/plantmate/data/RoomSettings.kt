package com.example.plantmate.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "room_settings")
data class RoomSettings(
    @PrimaryKey
    val id: Int = 1,
    val sunlight: String = "Medium",
    val humidity: String = "Medium",
    val temperature: String = "Medium"
)