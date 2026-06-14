package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ClonedAppDao {
    @Query("SELECT * FROM cloned_apps ORDER BY createdTimestamp DESC")
    fun getAllClonedApps(): Flow<List<ClonedApp>>

    @Query("SELECT * FROM cloned_apps WHERE id = :id")
    suspend fun getClonedAppById(id: Int): ClonedApp?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClonedApp(clonedApp: ClonedApp): Long

    @Update
    suspend fun updateClonedApp(clonedApp: ClonedApp)

    @Delete
    suspend fun deleteClonedApp(clonedApp: ClonedApp)

    // Settings queries
    @Query("SELECT * FROM app_settings WHERE id = 1 LIMIT 1")
    fun getSettingsFlow(): Flow<AppSettings?>

    @Query("SELECT * FROM app_settings WHERE id = 1 LIMIT 1")
    suspend fun getSettingsDirect(): AppSettings?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSettings(settings: AppSettings)
}
