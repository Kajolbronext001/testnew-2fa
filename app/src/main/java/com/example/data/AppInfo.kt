package com.example.data

import android.graphics.drawable.Drawable

data class AppInfo(
    val packageName: String,
    val appName: String,
    val isSystem: Boolean,
    val hasLaunchIntent: Boolean,
    val mockIconHue: Float = 0f // fallback customized color hue if unable to fetch package drawable
)
