package com.example.plantmate.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.plantmate.data.CareInstructions
import com.example.plantmate.data.Plant
import com.example.plantmate.data.PlantDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import com.example.plantmate.data.RoomSettings
import com.example.plantmate.data.PlantTask

class PlantViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = PlantDatabase.getDatabase(application).plantDao()

    val plants: Flow<List<Plant>> = dao.getAllPlants()

    fun addPlant(
        name: String,
        imageUrl: String?,
        status: String,
        scientificName: String?,
        description: String?,
        pruning: String?,
        sunlightInfo: String?,
        wateringInfo: String?,
        care_instructions: CareInstructions?
    ) {
        viewModelScope.launch {
            dao.insertPlant(
                Plant(
                    name = name,
                    imageUrl = imageUrl,
                    status = status,
                    scientificName = scientificName,
                    description = description,
                    pruning = pruning,
                    sunlightInfo = sunlightInfo,
                    wateringInfo = wateringInfo,
                    careInstructions = care_instructions
                )
            )
        }
    }

    private val taskDao = PlantDatabase.getDatabase(application).plantTaskDao()

    fun getTasksForPlant(plantId: Int) = taskDao.getTasksForPlant(plantId)

    fun addTask(plantId: Int, title: String) {
        viewModelScope.launch {
            taskDao.addTask(
                PlantTask(
                    plantId = plantId,
                    title = title
                )
            )
        }
    }

    fun deleteTask(task: PlantTask) {
        viewModelScope.launch {
            taskDao.deleteTask(task)
        }
    }

    fun setTaskDone(task: PlantTask, isDone: Boolean) {
        viewModelScope.launch {
            taskDao.updateTask(
                task.copy(isDone = isDone)
            )
        }
    }

    private val roomSettingsDao = PlantDatabase.getDatabase(application).roomSettingsDao()

    val roomSettings: Flow<RoomSettings?> = roomSettingsDao.getRoomSettings()

    fun saveRoomSettings(
        sunlight: String,
        humidity: String,
        temperature: String
    ) {
        viewModelScope.launch {
            roomSettingsDao.saveRoomSettings(
                RoomSettings(
                    sunlight = sunlight,
                    humidity = humidity,
                    temperature = temperature
                )
            )
        }
    }

    fun deletePlant(plant: Plant) {
        viewModelScope.launch {
            dao.deletePlant(plant)
        }
    }
}