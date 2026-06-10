package com.example.plantmate.data

import androidx.room.*

import kotlinx.coroutines.flow.Flow

@Dao
interface PlantCareTaskDao {

    @Query("SELECT * FROM plant_care_tasks WHERE plantId = :plantId")
    fun getCareTasksForPlant(plantId: Int): Flow<List<PlantCareTask>>

    @Insert
    suspend fun insertCareTask(task: PlantCareTask)

    @Update
    suspend fun updateCareTask(task: PlantCareTask)

    @Query("DELETE FROM plant_care_tasks WHERE plantId = :plantId")
    suspend fun deleteCareTasksForPlant(plantId: Int)
}