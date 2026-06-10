package com.example.plantmate.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "plant_care_tasks")
data class PlantCareTask(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val plantId: Int,
    val careType: String,
    val title: String,
    val instruction: String?,
    val intervalDays: Int,
    val lastDoneDate: String? = null
)