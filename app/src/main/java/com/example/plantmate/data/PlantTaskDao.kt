package com.example.plantmate.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PlantTaskDao {
    @Query("SELECT * FROM plant_tasks WHERE plantId = :plantId")
    fun getTasksForPlant(plantId: Int): Flow<List<PlantTask>>

    @Insert
    suspend fun addTask(task: PlantTask)

    @Delete
    suspend fun deleteTask(task: PlantTask)

    @Update
    suspend fun updateTask(task: PlantTask)
}