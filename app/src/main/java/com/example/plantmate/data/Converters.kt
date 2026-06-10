package com.example.plantmate.data

import androidx.room.TypeConverter
import com.google.gson.Gson

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromCareInstructions(value: CareInstructions?): String? {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toCareInstructions(value: String?): CareInstructions? {
        if (value.isNullOrBlank()) return null
        return gson.fromJson(value, CareInstructions::class.java)
    }
}