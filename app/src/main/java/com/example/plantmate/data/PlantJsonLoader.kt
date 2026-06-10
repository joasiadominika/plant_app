package com.example.plantmate.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object PlantJsonLoader {
    fun loadPlants(context: Context): List<PlantJson> {
        val json = context.assets
            .open("plants_catalog_with_care_instructions.json")
            .bufferedReader()
            .use { it.readText() }

        val type = object : TypeToken<List<PlantJson>>() {}.type
        return Gson().fromJson(json, type)
    }
}