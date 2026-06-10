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
    val wateringInfo: String?,
    val careInstructions: CareInstructions? = null
)

data class CareInstructions(
    val watering: CareInstruction?,
    val pruning: CareInstruction?,
    val sunlight: CareInstruction?,
    val repotting: CareInstruction?,
    val fertilizing: CareInstruction?
)

data class CareInstruction(
    val instruction: String?,
    val frequency_label: String?,
    val interval_days: Int?,
    val trigger: String?,
    val season_notes: List<String>?,
    val steps: List<String>?,
    val caution: String?,
    val source_section: String?
)