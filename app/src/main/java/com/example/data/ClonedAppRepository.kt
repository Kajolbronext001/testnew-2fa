package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ClonedAppRepository(private val clonedAppDao: ClonedAppDao) {
    val allClones: Flow<List<ClonedApp>> = clonedAppDao.getAllClonedApps()
    val settings: Flow<AppSettings> = clonedAppDao.getSettingsFlow().map { it ?: AppSettings() }

    suspend fun getClone(id: Int): ClonedApp? {
        return clonedAppDao.getClonedAppById(id)
    }

    suspend fun insertClone(clonedApp: ClonedApp): Long {
        return clonedAppDao.insertClonedApp(clonedApp)
    }

    suspend fun updateClone(clonedApp: ClonedApp) {
        clonedAppDao.updateClonedApp(clonedApp)
    }

    suspend fun deleteClone(clonedApp: ClonedApp) {
        clonedAppDao.deleteClonedApp(clonedApp)
    }

    suspend fun saveSettings(appSettings: AppSettings) {
        clonedAppDao.insertSettings(appSettings)
    }

    suspend fun getSettingsDirect(): AppSettings {
        return clonedAppDao.getSettingsDirect() ?: AppSettings().also {
            clonedAppDao.insertSettings(it)
        }
    }
}
