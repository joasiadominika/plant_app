package com.example.plantmate.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "plants")
data class Plant(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val imageUrl: String?,
    val status: String,
    val scientificName: String?,
    val description: String?,
    val pruning: String?,
    val sunlightInfo: String?,
    val wateringInfo: String?
)