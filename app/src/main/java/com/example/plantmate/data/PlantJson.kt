package com.example.plantmate.data

data class PlantJson(
    val id: Int,
    val searched_name: String,
    val common_name: String?,
    val scientific_name: List<String>?,
    val image_url: String?,
    val sunlight: List<String>?,
    val watering: String?,
    val care_level: String?,
    val description: String?,
    val care_guide: List<CareGuideJson>?,
    val care_instructions: CareInstructions?
)

data class CareGuideJson(
    val id: Int,
    val species_id: Int,
    val common_name: String?,
    val scientific_name: List<String>?,
    val section: List<CareSectionJson>?
)

data class CareSectionJson(
    val id: Int,
    val type: String,
    val description: String
)