package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cloned_apps")
data class ClonedApp(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val packageName: String,
    val appName: String,
    val cloneName: String,
    val sandboxPath: String,
    val isStopped: Boolean = true,
    val launchCount: Int = 0,
    val createdTimestamp: Long = System.currentTimeMillis(),
    val iconColorIndex: Int = 0, // Tint choice index
    val simulatedBrand: String = "Google Pixel 8",
    val simulatedAndroidVersion: String = "Android 14 (API 34)",
    val bypassVideoPath: String? = null,
    val permissionStorage: Boolean = true,
    val permissionCamera: Boolean = true,
    val permissionLocation: Boolean = true,
    val permissionContacts: Boolean = true
)

@Entity(tableName = "app_settings")
data class AppSettings(
    @PrimaryKey val id: Int = 1,
    val globalBypassVideoPath: String? = null,
    val disableFauxHardwareThrottle: Boolean = false,
    val lowResourceMode: Boolean = false,
    val experimentalVMAccelerator: Boolean = true,
    val sandboxLoggingVerbose: Boolean = true
)
