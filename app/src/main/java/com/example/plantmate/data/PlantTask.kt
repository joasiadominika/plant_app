package com.example.plantmate.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "plant_tasks")
data class PlantTask(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val plantId: Int,
    val title: String,
    val isDone: Boolean = false
)