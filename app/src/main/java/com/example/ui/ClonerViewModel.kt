package com.example.ui

import android.app.Application
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File

class ClonerViewModel(application: Application) : AndroidViewModel(application) {
    private val context = application.applicationContext
    private val database = AppDatabase.getDatabase(context)
    private val repository = ClonedAppRepository(database.clonedAppDao())

    // UI state flows
    val clonedApps: StateFlow<List<ClonedApp>> = repository.allClones
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<AppSettings> = repository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    private val _installedApps = MutableStateFlow<List<AppInfo>>(emptyList())
    val installedApps: StateFlow<List<AppInfo>> = _installedApps.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    // Logs for the active clone sandbox bootloader console
    private val _sandboxLogs = MutableStateFlow<List<String>>(emptyList())
    val sandboxLogs: StateFlow<List<String>> = _sandboxLogs.asStateFlow()

    private val _activeCloningApp = MutableStateFlow<ClonedApp?>(null)
    val activeCloningApp: StateFlow<ClonedApp?> = _activeCloningApp.asStateFlow()

    // Media properties
    private val _selectedVideoUri = MutableStateFlow<String?>(null)
    val selectedVideoUri: StateFlow<String?> = _selectedVideoUri.asStateFlow()

    private val _videoScaleType = MutableStateFlow("Fit") // Fit, Fill, CenterCrop, Zoom
    val videoScaleType: StateFlow<String> = _videoScaleType.asStateFlow()

    private val _videoPlayerState = MutableStateFlow("Stopped") // Playing, Paused, Stopped
    val videoPlayerState: StateFlow<String> = _videoPlayerState.asStateFlow()

    private val _isLandscape = MutableStateFlow(false)
    val isLandscape: StateFlow<Boolean> = _isLandscape.asStateFlow()

    private val _chosenCameraFilter = MutableStateFlow("None") // None, Night, Sepia, Cyber, Retro
    val chosenCameraFilter: StateFlow<String> = _chosenCameraFilter.asStateFlow()

    init {
        scanInstalledApps()
        loadInitialMedia()
    }

    private fun loadInitialMedia() {
        viewModelScope.launch {
            val dSettings = repository.getSettingsDirect()
            _selectedVideoUri.value = dSettings.globalBypassVideoPath
        }
    }

    fun scanInstalledApps() {
        viewModelScope.launch(Dispatchers.IO) {
            _isScanning.value = true
            val pm = context.packageManager
            val list = mutableListOf<AppInfo>()

            try {
                val apps = pm.getInstalledApplications(PackageManager.GET_META_DATA)
                for (app in apps) {
                    val appName = pm.getApplicationLabel(app).toString()
                    val packageName = app.packageName
                    val isSystem = (app.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                    val hasLaunchIntent = pm.getLaunchIntentForPackage(packageName) != null

                    // Compute stable mock icon color index based on package hash
                    val colorIndex = Math.abs(packageName.hashCode()) % 360

                    list.add(
                        AppInfo(
                            packageName = packageName,
                            appName = appName,
                            isSystem = isSystem,
                            hasLaunchIntent = hasLaunchIntent,
                            mockIconHue = colorIndex.toFloat()
                        )
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            // In case package manager returns very few or permission blocks, let's inject popular ones
            if (list.size < 5) {
                val popular = listOf(
                    Triple("WhatsApp", "com.whatsapp", 120f),
                    Triple("Facebook", "com.facebook.katana", 220f),
                    Triple("Instagram", "com.instagram.android", 340f),
                    Triple("YouTube", "com.google.android.youtube", 0f),
                    Triple("Spotify", "com.spotify.music", 140f),
                    Triple("Telegram", "org.telegram.messenger", 200f),
                    Triple("Gmail", "com.google.android.gm", 5f),
                    Triple("Chrome", "com.android.chrome", 45f)
                )
                for (item in popular) {
                    if (list.none { it.packageName == item.second }) {
                        list.add(
                            AppInfo(
                                packageName = item.second,
                                appName = item.first,
                                isSystem = false,
                                hasLaunchIntent = true,
                                mockIconHue = item.third
                            )
                        )
                    }
                }
            }

            // Sort non-system apps first, then alphabetically
            val sorted = list.sortedWith(compareBy({ it.isSystem }, { it.appName.lowercase() }))
            _installedApps.value = sorted
            _isScanning.value = false
        }
    }

    // App Sandbox Cloning
    fun cloneApp(
        appInfo: AppInfo,
        customName: String,
        simBrand: String,
        simAndroid: String,
        prefStorage: Boolean,
        prefCamera: Boolean,
        prefLocation: Boolean,
        prefContacts: Boolean
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            // Generate distinct mock profile paths
            val randomString = (1..6).map { ('a'..'z').random() }.joinToString("")
            val safeId = appInfo.appName.lowercase().replace(" ", "_")
            val spacePath = "/data/user/0/${context.packageName}/sandbox_space/profile_${randomString}/${safeId}"

            // Create directory simulation locally to make it tangible
            try {
                val dir = File(context.filesDir, "sandbox_space/profile_${randomString}/${safeId}")
                dir.mkdirs()
                File(dir, "app_preferences.xml").writeText("<map><string name=\"sandbox_id\">$randomString</string></map>")
                File(dir, "cache_dir").mkdirs()
                File(dir, "databases_dir").mkdirs()
            } catch (e: Exception) {
                e.printStackTrace()
            }

            // Save configuration
            val newClone = ClonedApp(
                packageName = appInfo.packageName,
                appName = appInfo.appName,
                cloneName = customName.ifBlank { "${appInfo.appName} (Clone)" },
                sandboxPath = spacePath,
                iconColorIndex = (appInfo.mockIconHue / 30).toInt() % 12,
                simulatedBrand = simBrand,
                simulatedAndroidVersion = simAndroid,
                bypassVideoPath = _selectedVideoUri.value,
                permissionStorage = prefStorage,
                permissionCamera = prefCamera,
                permissionLocation = prefLocation,
                permissionContacts = prefContacts
            )
            repository.insertClone(newClone)
        }
    }

    // Launch Cloned App Inside Immersive Console Simulation
    fun startClonedApp(app: ClonedApp) {
        viewModelScope.launch {
            _activeCloningApp.value = app
            _sandboxLogs.value = emptyList()

            // Update DB count & status
            val updated = app.copy(
                isStopped = false,
                launchCount = app.launchCount + 1
            )
            repository.updateClone(updated)

            // Trigger immersive logging sequence
            appendLog("⚙️ BOOTLOADER: Initializing Isolation Sandbox Profile...")
            delay(200)
            appendLog("📦 PACKAGE: Mapping binaries for ${app.packageName}")
            delay(150)
            appendLog("🛡️ SECURITY: Loading Linux Kernel Namespace containers... OK")
            delay(200)
            appendLog("📂 STORAGE: Mounting isolated environment data path:")
            appendLog("    -> Sandbox mount: ${app.sandboxPath}")
            delay(250)
            appendLog("🔒 SECCOMP: Applying custom hooks for Sandbox UID: ${4000 + app.id}")
            delay(150)
            appendLog("🌍 ENVIRONMENT: Emulating Hardware Specifications:")
            appendLog("    - Brand: ${app.simulatedBrand}")
            appendLog("    - OS: ${app.simulatedAndroidVersion}")
            delay(200)
            appendLog("🔗 PERMISSIONS ENFORCED:")
            appendLog("    - Storage: ${if (app.permissionStorage) "GRANT_LOCAL_SANDBOX" else "DENIED_BY_USER"}")
            appendLog("    - Camera: ${if (app.permissionCamera) "GRANT_MOCK_BYPASS_FEED" else "DENIED_BY_USER"}")
            appendLog("    - Location: ${if (app.permissionLocation) "GRANT_VIRTUAL_GPS" else "DENIED_BY_USER"}")
            appendLog("    - Contacts: ${if (app.permissionContacts) "GRANT_EMPTY_STUB" else "DENIED_BY_USER"}")
            delay(300)

            // Inject Custom Stream Bypass if Camera Permission is allowed
            if (app.permissionCamera) {
                if (!app.bypassVideoPath.isNullOrBlank()) {
                    appendLog("🎨 CAMERA OVERRIDE DETECTED:")
                    appendLog("    [HOOK] Redirecting android.hardware.camera2 frames...")
                    appendLog("    [FEED] Sourcing feed from video: ${app.bypassVideoPath}")
                } else if (!_selectedVideoUri.value.isNullOrBlank()) {
                    appendLog("🎨 CAMERA OVERRIDE DETECTED:")
                    appendLog("    [HOOK] Redirecting camera frames to global bypass video...")
                    appendLog("    [FEED] Sourcing: ${_selectedVideoUri.value}")
                } else {
                    appendLog("⚠️ CAMERA HOOK WARNING: Camera permission is active, but no Gallery Video is selected.")
                    appendLog("    Using standard camera feed mock default pattern noise.")
                }
            } else {
                appendLog("🚫 CAMERA DISBALED: Calls to camera stack will return empty frames.")
            }
            delay(200)

            appendLog("🚀 APPLICATION LAUNCH: ${app.cloneName} binary run successful!")
            delay(100)
        }
    }

    private fun appendLog(msg: String) {
        val currentLogs = _sandboxLogs.value.toMutableList()
        currentLogs.add(msg)
        _sandboxLogs.value = currentLogs
    }

    fun stopClonedApp(app: ClonedApp) {
        viewModelScope.launch {
            if (_activeCloningApp.value?.id == app.id) {
                _activeCloningApp.value = null
            }
            val updated = app.copy(isStopped = true)
            repository.updateClone(updated)
            appendLog("🛑 SHUTDOWN: Cloned instance Stopped successfully.")
        }
    }

    fun deleteClonedApp(app: ClonedApp) {
        viewModelScope.launch(Dispatchers.IO) {
            if (_activeCloningApp.value?.id == app.id) {
                _activeCloningApp.value = null
            }
            // Delete sandbox simulation files
            try {
                val baseDir = File(context.filesDir, "sandbox_space")
                val files = baseDir.listFiles()
                if (files != null) {
                    for (file in files) {
                        if (file.isDirectory) {
                            file.deleteRecursively()
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            repository.deleteClone(app)
        }
    }

    fun selectVideo(uriString: String) {
        viewModelScope.launch {
            _selectedVideoUri.value = uriString
            _videoPlayerState.value = "Playing"

            // Save to database settings
            val currentSettings = repository.getSettingsDirect()
            val updatedSettings = currentSettings.copy(globalBypassVideoPath = uriString)
            repository.saveSettings(updatedSettings)

            // Also update any active running cloner bypass video paths for alignment
            _activeCloningApp.value?.let { active ->
                val updatedVal = active.copy(bypassVideoPath = uriString)
                repository.updateClone(updatedVal)
                appendLog("🔄 LIVE RE-HOOK: Video Feed updated instantly to:")
                appendLog("    $uriString")
            }
        }
    }

    fun setVideoScaleType(scale: String) {
        _videoScaleType.value = scale
    }

    fun setVideoState(state: String) {
        _videoPlayerState.value = state
    }

    fun toggleOrientation() {
        _isLandscape.value = !_isLandscape.value
    }

    fun setCameraFilter(filter: String) {
        _chosenCameraFilter.value = filter
    }

    fun saveAppSettings(
        disableThrottle: Boolean,
        lowResource: Boolean,
        expVM: Boolean,
        loggingVerbose: Boolean
    ) {
        viewModelScope.launch {
            val current = repository.getSettingsDirect()
            val updated = current.copy(
                disableFauxHardwareThrottle = disableThrottle,
                lowResourceMode = lowResource,
                experimentalVMAccelerator = expVM,
                sandboxLoggingVerbose = loggingVerbose
            )
            repository.saveSettings(updated)
        }
    }

    fun clearAllSandboxData() {
        viewModelScope.launch(Dispatchers.IO) {
            // Delete simulated databases
            val list = clonedApps.value
            for (clone in list) {
                repository.deleteClone(clone)
            }
            // Delete storage folders completely
            try {
                val dir = File(context.filesDir, "sandbox_space")
                dir.deleteRecursively()
            } catch (e: Exception) {
                e.printStackTrace()
            }
            // Clear settings
            repository.saveSettings(AppSettings())
            _selectedVideoUri.value = null
            _activeCloningApp.value = null
        }
    }
}
