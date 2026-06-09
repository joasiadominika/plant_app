package com.example.plantmate.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface RoomSettingsDao {

    @Query("SELECT * FROM room_settings WHERE id = 1")
    fun getRoomSettings(): Flow<RoomSettings?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveRoomSettings(settings: RoomSettings)
}