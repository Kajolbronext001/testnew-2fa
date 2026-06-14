package com.example.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.VideoView
import android.widget.FrameLayout
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.AppInfo
import com.example.data.ClonedApp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

// Color palette constants for the sleek cyber-sandbox theme
val DarkBg = Color(0xFF0F1016)
val CardBg = Color(0xFF181A26)
val AccentNeonGreen = Color(0xFF00FF87)
val AccentNeoBlue = Color(0xFF60EFFF)
val AccentNeonPurple = Color(0xFFBD00FF)
val TextLight = Color(0xFFF1F5F9)
val TextMuted = Color(0xFF94A3B8)

// List of custom icon palettes for cloned profile branding
val CLONE_COL_THEMES = listOf(
    Color(0xFFFF5252), // Red
    Color(0xFF448AFF), // Blue
    Color(0xFF00E676), // Green
    Color(0xFFFFD600), // Yellow
    Color(0xFFFF1744), // Pink
    Color(0xFF00E5FF), // Cyan
    Color(0xFFD500F9), // Purple
    Color(0xFFFF9100), // Orange
    Color(0xFF8D6E63), // Brown
    Color(0xFF78909C), // Slate
    Color(0xFF26A69A), // Teal
    Color(0xFFC5E1A5)  // Lime
)

// List of devices to emulate during sandbox launch
val SIMULATED_DEVICES = listOf(
    "Google Pixel 8 Pro",
    "Samsung Galaxy S24 Ultra",
    "Xiaomi 14 Pro",
    "OnePlus 12",
    "RedMagic 9 Pro (Gaming)"
)

val SIMULATED_OS_VERSIONS = listOf(
    "Android 14 (API 34)",
    "Android 13 (API 33)",
    "Android 12 (API 32)"
)

// Remote fallback sample videos to facilitate testing out of the box
val STAGE_FALLBACK_VIDEOS = listOf(
    "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
    "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"
)

// ==========================================
// 1. HOME PAGE
// ==========================================
@Composable
fun HomeScreen(
    viewModel: ClonerViewModel,
    onNavigateToApps: () -> Unit,
    onNavigateToMedia: () -> Unit,
    onNavigateToClones: () -> Unit
) {
    val clones by viewModel.clonedApps.collectAsState()
    val activeVideo by viewModel.selectedVideoUri.collectAsState()
    val statsActiveCount = clones.count { !it.isStopped }
    val isLandscape by viewModel.isLandscape.collectAsState()

    val localScroll = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(localScroll)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(16.dp)
        ) {
            // Header Card with beautiful cyber glow
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBg),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, Brush.horizontalGradient(listOf(AccentNeoBlue, AccentNeonPurple))),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .drawBehind {
                            drawCircle(
                                color = AccentNeonPurple.copy(alpha = 0.08f),
                                radius = size.minDimension / 1.5f,
                                center = Offset(size.width * 0.8f, size.height * 0.2f)
                            )
                        }
                        .padding(24.dp)
                ) {
                    Column {
                        Text(
                            text = "Sandbox Environment Active",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentNeoBlue,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        Text(
                            text = "অ্যান্ড্রয়েড অ্যাপ ক্লোনার",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextLight,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        Text(
                            text = "একটি সুরক্ষিত ও স্বয়ংসম্পূর্ণ Sandbox আইসোলেশন ও লাইভ ক্যামেরা ফিড মডিউল।",
                            fontSize = 14.sp,
                            color = TextMuted,
                            lineHeight = 20.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .background(Color.Black.copy(0.3f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (clones.isNotEmpty()) AccentNeonGreen else Color.Gray)
                            )
                            Text(
                                text = "সিস্টেম স্ট্যাটাস: ${if (clones.isNotEmpty()) "অনলাইন" else "ফাঁকা"}",
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                color = TextLight
                            )
                        }
                    }
                }
            }

            // Quick Stats Row
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp)
            ) {
                StatCard(
                    title = "মোট ক্লোন অ্যাপ",
                    value = "${clones.size}",
                    icon = Icons.Default.Layers,
                    color = AccentNeonPurple,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "সক্রিয় স্যান্ডবক্স",
                    value = "$statsActiveCount",
                    icon = Icons.Default.FlashOn,
                    color = AccentNeonGreen,
                    modifier = Modifier.weight(1f)
                )
            }

            // Camera Feed Bypass Status Panel
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBg),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Videocam,
                                contentDescription = "Camera Bypass",
                                tint = AccentNeoBlue,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = "ক্যামেরা বাইপাস স্ট্যাটাস",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextLight
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (!activeVideo.isNullOrBlank()) AccentNeonGreen.copy(0.1f) else Color.Red.copy(0.1f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (!activeVideo.isNullOrBlank()) "সক্রিয় (ACTIVE)" else "বন্ধ (INACTIVE)",
                                color = if (!activeVideo.isNullOrBlank()) AccentNeonGreen else Color.Red,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (!activeVideo.isNullOrBlank()) {
                            "বর্তমানে গ্যালারি থেকে নির্বাচিত ভিডিওটি লাইভ ক্যামেরার ফিড হিসেবে বাইপাস করার জন্য প্রস্তুত আছে।"
                        } else {
                            "কোন ক্যামেরা বাইপাস মিডিয়া নির্বাচন করা নেই। ক্যামেরা ওপেন করলে বাইপাস কাজ করতে Media Preview পেজ থেকে ভিডিও সেট করুন।"
                        },
                        fontSize = 13.sp,
                        color = TextMuted,
                        lineHeight = 18.sp
                    )

                    if (!activeVideo.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Black.copy(0.3f), RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Icon(Icons.Default.Movie, contentDescription = null, tint = AccentNeoBlue, modifier = Modifier.size(16.dp))
                            Text(
                                text = File(activeVideo!!).name.ifBlank { "নির্বাচিত গ্যালারি ভিডিও" },
                                fontSize = 12.sp,
                                color = TextLight,
                                overflow = TextOverflow.Ellipsis,
                                maxLines = 1,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = onNavigateToMedia,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AccentNeoBlue),
                        border = BorderStroke(1.dp, AccentNeoBlue.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth().testTag("setup_bypass_btn")
                    ) {
                        Text("ভিডিও বাইপাস কনফিগার করুন")
                    }
                }
            }

            // Quick Navigation Shortcuts
            Text(
                text = "কুইক অ্যাকশন",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextLight,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                QuickActionItem(
                    label = "নতুন ক্লোন",
                    description = "অ্যাপ নির্বাচন করুন",
                    icon = Icons.Default.AddBox,
                    color = AccentNeoBlue,
                    onClick = onNavigateToApps,
                    modifier = Modifier.weight(1f).testTag("home_add_btn")
                )
                QuickActionItem(
                    label = "ক্লোন ম্যানেজার",
                    description = "সব স্যান্ডবক্স দেখুন",
                    icon = Icons.Default.Dns,
                    color = AccentNeonPurple,
                    onClick = onNavigateToClones,
                    modifier = Modifier.weight(1f).testTag("home_manager_btn")
                )
            }
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardBg),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = value, fontSize = 26.sp, fontWeight = FontWeight.Black, color = TextLight)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = title, fontSize = 12.sp, color = TextMuted)
        }
    }
}

@Composable
fun QuickActionItem(
    label: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardBg),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(color.copy(0.1f))
                    .padding(8.dp)
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = label, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextLight)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = description, fontSize = 11.sp, color = TextMuted)
        }
    }
}


// ==========================================
// 2. INSTALLED APPS SCREEN
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InstalledAppsScreen(
    viewModel: ClonerViewModel,
    onNavigateToClones: () -> Unit
) {
    val installedList by viewModel.installedApps.collectAsState()
    val isScanning by viewModel.isScanning.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedAppForClone by remember { mutableStateOf<AppInfo?>(null) }

    val filteredList = remember(searchQuery, installedList) {
        installedList.filter {
            it.appName.contains(searchQuery, ignoreCase = true) ||
                    it.packageName.contains(searchQuery, ignoreCase = true)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(16.dp)
        ) {
            Text(
                text = "ইনস্টল অ্যাপ তালিকা",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextLight,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            Text(
                text = "আইসোলেটেড স্যান্ডবক্স ক্লোন তৈরি করতে নিচের যেকোনো একটি অ্যাপ নির্বাচন করুন",
                fontSize = 13.sp,
                color = TextMuted,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Search input
            TextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("অ্যাপ খুঁজুন...", color = TextMuted) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextMuted) },
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedTextColor = TextLight,
                    unfocusedTextColor = TextLight,
                    focusedContainerColor = CardBg,
                    unfocusedContainerColor = CardBg,
                    disabledContainerColor = CardBg,
                    focusedIndicatorColor = AccentNeoBlue,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .testTag("app_search_field")
            )

            if (isScanning) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = AccentNeoBlue)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("ডিভাইস স্ক্যান করা হচ্ছে...", color = TextMuted, fontSize = 14.sp)
                    }
                }
            } else {
                if (filteredList.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("কোনো অ্যাপ পাওয়া যায়নি", color = TextMuted)
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(filteredList) { app ->
                            AppListItem(
                                app = app,
                                onClick = { selectedAppForClone = app }
                            )
                        }
                    }
                }
            }
        }

        // Custom Cloning Bottom Sheet Configuration
        if (selectedAppForClone != null) {
            CloneConfigDialog(
                app = selectedAppForClone!!,
                onDismiss = { selectedAppForClone = null },
                onCloneConfirmed = { name, brand, os, store, cam, loc, cont ->
                    viewModel.cloneApp(selectedAppForClone!!, name, brand, os, store, cam, loc, cont)
                    selectedAppForClone = null
                    onNavigateToClones()
                }
            )
        }
    }
}

@Composable
fun AppListItem(
    app: AppInfo,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardBg),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("app_item_${app.packageName}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(12.dp)
        ) {
            // Simulated App Icon with customizable hue rotation
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.radialGradient(
                            listOf(
                                Color.hsl(app.mockIconHue, 0.8f, 0.6f),
                                Color.hsl(app.mockIconHue, 0.9f, 0.3f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Android,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.appName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextLight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = app.packageName,
                    fontSize = 12.sp,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Badges
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (app.isSystem) {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF334155), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("SYSTEM", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = TextLight)
                    }
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun CloneConfigDialog(
    app: AppInfo,
    onDismiss: () -> Unit,
    onCloneConfirmed: (String, String, String, Boolean, Boolean, Boolean, Boolean) -> Unit
) {
    var customName by remember { mutableStateOf("${app.appName} (Clone)") }
    var selectedBrand by remember { mutableStateOf(SIMULATED_DEVICES[0]) }
    var selectedOS by remember { mutableStateOf(SIMULATED_OS_VERSIONS[0]) }

    var storagePerm by remember { mutableStateOf(true) }
    var cameraPerm by remember { mutableStateOf(true) }
    var locationPerm by remember { mutableStateOf(true) }
    var contactsPerm by remember { mutableStateOf(false) }

    var isBrandMenuExpanded by remember { mutableStateOf(false) }
    var isOSMenuExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardBg,
        textContentColor = TextLight,
        titleContentColor = TextLight,
        title = {
            Column {
                Text("ক্লোন কনফিগারেশন", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("${app.appName} এর জন্য Sandbox সেটআপ করুন", fontSize = 12.sp, color = TextMuted)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Name Field
                OutlinedTextField(
                    value = customName,
                    onValueChange = { customName = it },
                    label = { Text("ক্লোন ফাইলের কাস্টম নাম") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextLight,
                        unfocusedTextColor = TextLight,
                        focusedBorderColor = AccentNeoBlue,
                        unfocusedBorderColor = TextMuted
                    ),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("clone_name_input")
                )

                // Simulated Device Spec dropdown simulations
                Column {
                    Text("হার্ডওয়্যার এমুলেশন প্রোফাইল", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextLight)
                    Spacer(modifier = Modifier.height(6.dp))

                    Box {
                        OutlinedButton(
                            onClick = { isBrandMenuExpanded = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextLight),
                            border = BorderStroke(1.dp, TextMuted),
                            modifier = Modifier.fillMaxWidth().testTag("brand_dropdown_btn")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(selectedBrand, fontSize = 13.sp)
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            }
                        }
                        DropdownMenu(
                            expanded = isBrandMenuExpanded,
                            onDismissRequest = { isBrandMenuExpanded = false },
                            modifier = Modifier.background(CardBg)
                        ) {
                            SIMULATED_DEVICES.forEach { d ->
                                DropdownMenuItem(
                                    text = { Text(d, color = TextLight) },
                                    onClick = {
                                        selectedBrand = d
                                        isBrandMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Box {
                        OutlinedButton(
                            onClick = { isOSMenuExpanded = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextLight),
                            border = BorderStroke(1.dp, TextMuted),
                            modifier = Modifier.fillMaxWidth().testTag("os_dropdown_btn")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(selectedOS, fontSize = 13.sp)
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            }
                        }
                        DropdownMenu(
                            expanded = isOSMenuExpanded,
                            onDismissRequest = { isOSMenuExpanded = false },
                            modifier = Modifier.background(CardBg)
                        ) {
                            SIMULATED_OS_VERSIONS.forEach { os ->
                                DropdownMenuItem(
                                    text = { Text(os, color = TextLight) },
                                    onClick = {
                                        selectedOS = os
                                        isOSMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Faux Sandbox Permissions
                Column {
                    Text("স্যান্ডবক্স অনুমতিসমূহ (Hardware Hooks)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextLight)
                    Spacer(modifier = Modifier.height(4.dp))

                    PermissionSwitchRow("স্টোরেজ আইসোলেশন", "অ্যাপ সম্পূর্ণ আলাদা ফাইল স্টোরেজে অ্যাক্সেস পাবে", storagePerm) { storagePerm = it }
                    PermissionSwitchRow("ক্যামেরা বাইপাস", "গ্যালারি সিলেক্টেড ভিডিও ভার্চুয়াল ফিড হিসেবে যাবে", cameraPerm) { cameraPerm = it }
                    PermissionSwitchRow("ভার্চুয়াল লোকেশন (GPS)", "জিপিএস কল মক সিস্টেমে রি-রুট হবে", locationPerm) { locationPerm = it }
                    PermissionSwitchRow("যোগাযোগ তালিকা (Contacts)", "খালি ও ফেক কন্টাক্ট ডিরেক্টরি সাবমিট হবে", contactsPerm) { contactsPerm = it }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onCloneConfirmed(customName, selectedBrand, selectedOS, storagePerm, cameraPerm, locationPerm, contactsPerm)
                },
                colors = ButtonDefaults.buttonColors(containerColor = AccentNeonPurple),
                modifier = Modifier.testTag("confirm_clone_btn")
            ) {
                Text("ক্লোন করুন", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = TextMuted)
            ) {
                Text("বাতিল")
            }
        }
    )
}

@Composable
fun PermissionSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextLight)
            Text(subtitle, fontSize = 11.sp, color = TextMuted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = AccentNeoBlue,
                checkedTrackColor = AccentNeoBlue.copy(alpha = 0.5f),
                uncheckedThumbColor = TextMuted,
                uncheckedTrackColor = Color.Black.copy(0.3f)
            )
        )
    }
}


// ==========================================
// 3. CLONE MANAGER SCREEN (WITH SIMULATOR)
// ==========================================
@Composable
fun CloneManagerScreen(
    viewModel: ClonerViewModel,
    onNavigateToMedia: () -> Unit
) {
    val clones by viewModel.clonedApps.collectAsState()
    val runningApp by viewModel.activeCloningApp.collectAsState()
    val logs by viewModel.sandboxLogs.collectAsState()

    var showAppInfoDialog by remember { mutableStateOf<ClonedApp?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
    ) {
        if (runningApp != null) {
            // Immersive Custom Live Sandbox Terminal & Emulation Shell
            LiveSandboxContainer(
                app = runningApp!!,
                logs = logs,
                viewModel = viewModel,
                onClose = { viewModel.stopClonedApp(runningApp!!) },
                onNavigateToMedia = onNavigateToMedia
            )
        } else {
            // Standard Clone Manager Grid View
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(16.dp)
            ) {
                Text(
                    text = "ক্লোন ম্যানেজার",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextLight,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                Text(
                    text = "আপনার আইসোলেটেড প্রোফাইলগুলো এখানে পরিচালনা ও রান করুন।",
                    fontSize = 13.sp,
                    color = TextMuted,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                if (clones.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.LayersClear,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(60.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("কোনো অ্যাপ ক্লোন করা হয়নি", color = TextMuted, fontSize = 16.sp)
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 300.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(clones) { clone ->
                            CloneAppCard(
                                clone = clone,
                                onStart = { viewModel.startClonedApp(clone) },
                                onStop = { viewModel.stopClonedApp(clone) },
                                onDelete = { viewModel.deleteClonedApp(clone) },
                                onViewInfo = { showAppInfoDialog = clone }
                            )
                        }
                    }
                }
            }
        }

        if (showAppInfoDialog != null) {
            AppInfoDetailsDialog(
                clone = showAppInfoDialog!!,
                onDismiss = { showAppInfoDialog = null }
            )
        }
    }
}

@Composable
fun CloneAppCard(
    clone: ClonedApp,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onDelete: () -> Unit,
    onViewInfo: () -> Unit
) {
    val customColor = CLONE_COL_THEMES[clone.iconColorIndex % CLONE_COL_THEMES.size]

    Card(
        colors = CardDefaults.cardColors(containerColor = CardBg),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("clone_card_${clone.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Brush.linearGradient(listOf(customColor, customColor.copy(0.4f)))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Android, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                    Column {
                        Text(
                            text = clone.cloneName,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextLight,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = clone.packageName,
                            fontSize = 12.sp,
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Top state indicator
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (!clone.isStopped) AccentNeonGreen.copy(0.12f) else Color.Red.copy(0.12f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (!clone.isStopped) "RUNNING" else "STOPPED",
                        color = if (!clone.isStopped) AccentNeonGreen else Color.Red,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Spec emulator tags
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.25f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(clone.simulatedBrand, color = AccentNeoBlue, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                }
                Box(
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.25f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(clone.simulatedAndroidVersion, color = AccentNeonPurple, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Permission Quick Indicators Icons
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("অনুমতি:", fontSize = 11.sp, color = TextMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PermIndicator(Icons.Default.Save, "Storage", clone.permissionStorage)
                    PermIndicator(Icons.Default.CameraAlt, "Camera", clone.permissionCamera)
                    PermIndicator(Icons.Default.MyLocation, "Location", clone.permissionLocation)
                    PermIndicator(Icons.Default.Contacts, "Contacts", clone.permissionContacts)
                }
            }

            Divider(color = Color.White.copy(0.06f), modifier = Modifier.padding(vertical = 12.dp))

            // Bottom action bar
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                TextButton(
                    onClick = onViewInfo,
                    colors = ButtonDefaults.textButtonColors(contentColor = AccentNeoBlue)
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("অনুরূপ বিবরণ", fontSize = 12.sp)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = onDelete,
                        colors = IconButtonDefaults.iconButtonColors(contentColor = Color.Red.copy(0.8f))
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete Sandbox")
                    }

                    if (clone.isStopped) {
                        Button(
                            onClick = onStart,
                            colors = ButtonDefaults.buttonColors(containerColor = AccentNeonGreen),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("start_clone_${clone.id}")
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("রান করুন", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    } else {
                        Button(
                            onClick = onStop,
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Stop, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("থামান", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PermIndicator(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    desc: String,
    allowed: Boolean
) {
    Icon(
        imageVector = icon,
        contentDescription = desc,
        tint = if (allowed) AccentNeonGreen else TextMuted.copy(0.3f),
        modifier = Modifier.size(14.dp)
    )
}

@Composable
fun AppInfoDetailsDialog(
    clone: ClonedApp,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardBg,
        titleContentColor = TextLight,
        textContentColor = TextLight,
        title = { Text(clone.cloneName, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                InfoLabel("মূল প্যাকেজ (Package ID)", clone.packageName)
                InfoLabel("ভার্চুয়াল মাউন্ট পাথ (Sandbox Path)", clone.sandboxPath)
                InfoLabel("এমুলেটেড ডিভাইস মডেল", clone.simulatedBrand)
                InfoLabel("এমুলেটেড ওএস সংস্করণ", clone.simulatedAndroidVersion)
                InfoLabel("মোট চালনার সংখ্যা (Launch Count)", "${clone.launchCount} বার")
                InfoLabel("আইসোলেশন কন্টেইনার আইডি", "SANDBOX_CTX_4${clone.id}39")
                InfoLabel(
                    "অনুমতি কনফিগারেশন",
                    "স্টোরেজ: ${if (clone.permissionStorage) "Isolate" else "Denied"}, " +
                            "ক্যামেরা: ${if (clone.permissionCamera) "Bypassed" else "Denied"}, " +
                            "জিপিএস: ${if (clone.permissionLocation) "Virtual GPS" else "Denied"}"
                )
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = AccentNeoBlue)) {
                Text("বন্ধ করুন", color = Color.Black)
            }
        }
    )
}

@Composable
fun InfoLabel(label: String, value: String) {
    Column {
        Text(label, fontSize = 11.sp, color = TextMuted)
        Text(value, fontSize = 13.sp, color = TextLight, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Medium)
    }
}


// ==========================================
// 4. IMMERSIVE SANDBOX CONTAINER EXECUTOR VIEW
// ==========================================
@Composable
fun LiveSandboxContainer(
    app: ClonedApp,
    logs: List<String>,
    viewModel: ClonerViewModel,
    onClose: () -> Unit,
    onNavigateToMedia: () -> Unit
) {
    val activeVideo by viewModel.selectedVideoUri.collectAsState()
    val videoScaleType by viewModel.videoScaleType.collectAsState()
    val activeFilter by viewModel.chosenCameraFilter.collectAsState()

    var activeTabInSandbox by remember { mutableStateOf("LIVE_FEED") } // LIVE_FEED, CONSOLE_LOGS

    val localLogState = rememberLazyListState()

    // Auto-scroll logs to bottom
    LaunchedEffect(logs.size) {
        if (logs.isNotEmpty()) {
            localLogState.animateScrollToItem(logs.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07080C))
    ) {
        // Status Top Action Bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .background(CardBg)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(AccentNeonGreen)
                )
                Column {
                    Text(app.cloneName, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextLight)
                    Text("ভার্চুয়াল এমুলেশন সেশন", fontSize = 11.sp, color = AccentNeoBlue, fontFamily = FontFamily.Monospace)
                }
            }

            Button(
                onClick = onClose,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.ExitToApp, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("ক্লোন থামান", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Sub Navigation inside Running Sandbox
        TabRow(
            selectedTabIndex = if (activeTabInSandbox == "LIVE_FEED") 0 else 1,
            containerColor = Color(0xFF141522),
            contentColor = AccentNeoBlue,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[if (activeTabInSandbox == "LIVE_FEED") 0 else 1]),
                    color = AccentNeoBlue
                )
            }
        ) {
            Tab(
                selected = activeTabInSandbox == "LIVE_FEED",
                onClick = { activeTabInSandbox = "LIVE_FEED" },
                text = { Text("ক্যামেরা বাইপাস পরীক্ষা (Live Camera Hook)", fontSize = 13.sp, fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = activeTabInSandbox == "CONSOLE_LOGS",
                onClick = { activeTabInSandbox = "CONSOLE_LOGS" },
                text = { Text("ভার্চুয়াল কনসোল লগ (VM Terminal)", fontSize = 13.sp, fontWeight = FontWeight.Bold) }
            )
        }

        if (activeTabInSandbox == "LIVE_FEED") {
            // Immersive Camera Feed Bypass screen simulator! This demonstrates hooks.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                if (activeVideo.isNullOrBlank()) {
                    // Fallback visual simulation generator helper when no video URL loaded yet
                    SimulationMatrixView(
                        onConfigure = onNavigateToMedia,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    // Active Video Feed hijacked directly inside the simulated Smartphone Camera View
                    Box(modifier = Modifier.fillMaxSize()) {
                        // Apply filters based on choice
                        VideoViewNativeWrapper(
                            uriString = activeVideo!!,
                            scaleType = videoScaleType,
                            isPlaying = true,
                            isLandscape = false,
                            modifier = Modifier.fillMaxSize(),
                            cameraFilter = activeFilter
                        )

                        // Smartphone Overlay Grids and UI details to prove Bypass capture
                        CameraHudOverlay(
                            appName = app.cloneName,
                            deviceSpec = app.simulatedBrand,
                            activeFilter = activeFilter,
                            onFilterChange = { viewModel.setCameraFilter(it) }
                        )
                    }
                }
            }
        } else {
            // Console VM shell logs representation
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color.Black)
                    .padding(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    Text("TERMINAL SHELL OUTPUT: LOGS_VERBOSE", fontSize = 11.sp, color = TextMuted, fontFamily = FontFamily.Monospace)
                    Box(
                        modifier = Modifier
                            .background(AccentNeonPurple.copy(0.15f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("COMPILING", color = AccentNeonPurple, fontSize = 9.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    }
                }

                Divider(color = Color.White.copy(0.12f), modifier = Modifier.padding(bottom = 12.dp))

                LazyColumn(
                    state = localLogState,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(logs) { log ->
                        Text(
                            text = log,
                            color = if (log.contains("🚫") || log.contains("⚠️")) Color.Yellow else if (log.contains("🚀") || log.contains("GRANT")) AccentNeonGreen else TextLight,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VideoViewNativeWrapper(
    uriString: String,
    scaleType: String,
    isPlaying: Boolean,
    isLandscape: Boolean,
    modifier: Modifier = Modifier,
    cameraFilter: String = "None"
) {
    val context = LocalContext.current
    val finalUri = remember(uriString) {
        if (uriString.startsWith("http://") || uriString.startsWith("https://")) {
            Uri.parse(uriString)
        } else {
            Uri.fromFile(File(uriString))
        }
    }

    Box(
        modifier = modifier
            .background(Color.Black)
            .testTag("native_video_player"),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            factory = { ctx ->
                FrameLayout(ctx).apply {
                    val videoView = VideoView(ctx).apply {
                        setVideoURI(finalUri)
                        setOnPreparedListener { mp ->
                            mp.isLooping = true
                            if (isPlaying) {
                                start()
                            }
                        }
                    }
                    addView(videoView)
                }
            },
            update = { viewGroup ->
                val videoView = viewGroup.getChildAt(0) as? VideoView
                if (videoView != null) {
                    if (isPlaying) {
                        if (!videoView.isPlaying) videoView.start()
                    } else {
                        videoView.pause()
                    }

                    // Dynamically set Layout params to match Crop ScaleTypes!
                    val layoutParams = videoView.layoutParams as FrameLayout.LayoutParams
                    when (scaleType) {
                        "Fit" -> {
                            layoutParams.width = FrameLayout.LayoutParams.MATCH_PARENT
                            layoutParams.height = FrameLayout.LayoutParams.WRAP_CONTENT
                            layoutParams.gravity = android.view.Gravity.CENTER
                        }
                        "Fill" -> {
                            layoutParams.width = FrameLayout.LayoutParams.MATCH_PARENT
                            layoutParams.height = FrameLayout.LayoutParams.MATCH_PARENT
                            layoutParams.gravity = android.view.Gravity.FILL
                        }
                        "CenterCrop" -> {
                            // Emulate CenterCrop inside view Group
                            layoutParams.width = FrameLayout.LayoutParams.MATCH_PARENT
                            layoutParams.height = FrameLayout.LayoutParams.MATCH_PARENT
                            layoutParams.gravity = android.view.Gravity.CENTER
                        }
                        "Zoom" -> {
                            // Expand beyond dimensions
                            layoutParams.width = (context.resources.displayMetrics.widthPixels * 1.3).toInt()
                            layoutParams.height = FrameLayout.LayoutParams.MATCH_PARENT
                            layoutParams.gravity = android.view.Gravity.CENTER
                        }
                        else -> {
                            layoutParams.width = FrameLayout.LayoutParams.MATCH_PARENT
                            layoutParams.height = FrameLayout.LayoutParams.MATCH_PARENT
                        }
                    }
                    videoView.layoutParams = layoutParams
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Simulated Tint/Overlay Canvas to render the camera-bypass filters
        Canvas(modifier = Modifier.fillMaxSize()) {
            when (cameraFilter) {
                "Night" -> {
                    drawRect(color = Color(0x3F00FF66)) // Green nightvision tinted filter
                }
                "Sepia" -> {
                    drawRect(color = Color(0x3FAF8B50)) // Sepia classical warm filter
                }
                "Cyber" -> {
                    drawRect(color = Color(0x3FBD00FF)) // Cyber neon violet filter
                }
                "Retro" -> {
                    drawRect(color = Color(0x3F00E5FF)) // Retro tech scanlines helper colors
                }
            }
        }
    }
}

@Composable
fun SimulationMatrixView(
    onConfigure: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition()
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .background(Color.Black)
            .padding(24.dp)
    ) {
        // High-Quality Synthetic Test Pattern Spinner as fallback
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(150.dp)
                .drawBehind {
                    drawCircle(
                        color = AccentNeonPurple.copy(0.15f),
                        style = Stroke(width = 2.dp.toPx())
                    )
                    drawCircle(
                        color = AccentNeoBlue.copy(0.25f),
                        radius = size.minDimension / 3,
                        style = Stroke(width = 4.dp.toPx())
                    )
                }
        ) {
            Canvas(modifier = Modifier.size(110.dp)) {
                // Spinning crosshair grids
                val radius = size.minDimension / 2
                drawCircle(color = AccentNeonGreen.copy(0.4f), style = Stroke(width = 1.dp.toPx()))
                drawLine(
                    color = AccentNeonGreen,
                    start = Offset(0f, size.height/2),
                    end = Offset(size.width, size.height/2),
                    strokeWidth = 2f
                )
                drawLine(
                    color = AccentNeonGreen,
                    start = Offset(size.width/2, 0f),
                    end = Offset(size.width/2, size.height),
                    strokeWidth = 2f
                )
            }
            Icon(
                imageVector = Icons.Default.Camera,
                contentDescription = null,
                tint = AccentNeoBlue,
                modifier = Modifier.size(40.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "ভার্চুয়াল ক্যামেরা বাইপাস মডিউল",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = AccentNeoBlue
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "লাইভ ক্যামেরা ফিডের পরিবর্তে আপনার গ্যালারির ভিডিওটি চালাতে নিচে ক্লিক করে ভিডিও নির্বাচন করুন।",
            fontSize = 12.sp,
            color = TextMuted,
            textAlign = TextAlign.Center,
            lineHeight = 18.sp,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onConfigure,
            colors = ButtonDefaults.buttonColors(containerColor = AccentNeonGreen),
            shape = RoundedCornerShape(10.dp)
        ) {
            Icon(Icons.Default.UploadFile, contentDescription = null, tint = Color.Black)
            Spacer(modifier = Modifier.width(6.dp))
            Text("গ্যালারি থেকে ভিডিও দিন", color = Color.Black, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun CameraHudOverlay(
    appName: String,
    deviceSpec: String,
    activeFilter: String,
    onFilterChange: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Red flashing record dot
        val infiniteTransition = rememberInfiniteTransition()
        val blinkAlpha by infiniteTransition.animateFloat(
            initialValue = 0.2f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            )
        )

        // Top HUD specs
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .background(Color.Black.copy(0.4f), RoundedCornerShape(10.dp))
                .padding(10.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color.Red.copy(blinkAlpha))
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("SEC_BYPASS_ON", color = Color.Red, fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                }
                Text("FPS: 60.3 | COMPRESSION: OFF (RAW)", color = TextLight, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("MODEL: $deviceSpec", color = AccentNeoBlue, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                Text("[HOOK]: Camera2.CAPTURE_STREAM", color = AccentNeonGreen, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
            }
        }

        // Camera frame guides (corners)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val length = 30.dp.toPx()
            val thickness = 2.dp.toPx()
            // Top Left
            drawLine(AccentNeoBlue, Offset(0f, 0f), Offset(length, 0f), thickness)
            drawLine(AccentNeoBlue, Offset(0f, 0f), Offset(0f, length), thickness)
            // Top Right
            drawLine(AccentNeoBlue, Offset(size.width, 0f), Offset(size.width - length, 0f), thickness)
            drawLine(AccentNeoBlue, Offset(size.width, 0f), Offset(size.width, length), thickness)
            // Bottom Left
            drawLine(AccentNeoBlue, Offset(0f, size.height), Offset(length, size.height), thickness)
            drawLine(AccentNeoBlue, Offset(0f, size.height), Offset(0f, size.height - length), thickness)
            // Bottom Right
            drawLine(AccentNeoBlue, Offset(size.width, size.height), Offset(size.width - length, size.height), thickness)
            drawLine(AccentNeoBlue, Offset(size.width, size.height), Offset(size.width, size.height - length), thickness)
        }

        // Bottom Filter bar + active bypass logs
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            // Live Hook status log
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(0.6f), RoundedCornerShape(8.dp))
                    .padding(8.dp)
            ) {
                Text(
                    text = "🚨 HOOK STATUS: SUCCESS -> camera_feed dynamically redirected to selected gallery video buffer! Emulated app \"$appName\" is actively running with this feed.",
                    color = AccentNeonGreen,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    lineHeight = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Filters selection
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(0.7f), RoundedCornerShape(12.dp))
                    .padding(8.dp)
            ) {
                Text("ফিল্টার:", color = TextLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    FilterBadge("স্বাভাবিক", activeFilter == "None") { onFilterChange("None") }
                    FilterBadge("Sepia", activeFilter == "Sepia") { onFilterChange("Sepia") }
                    FilterBadge("Night", activeFilter == "Night") { onFilterChange("Night") }
                    FilterBadge("Cyber", activeFilter == "Cyber") { onFilterChange("Cyber") }
                }
            }
        }
    }
}

@Composable
fun FilterBadge(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (selected) AccentNeoBlue else Color.DarkGray.copy(0.4f))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            label,
            color = if (selected) Color.Black else TextLight,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}


// ==========================================
// 5. MEDIA PREVIEW SCREEN (GALLERY/STORAGE VIDEO SELECTOR)
// ==========================================
@Composable
fun MediaPreviewScreen(
    viewModel: ClonerViewModel
) {
    val selectedVideo by viewModel.selectedVideoUri.collectAsState()
    val scaleType by viewModel.videoScaleType.collectAsState()
    val playerState by viewModel.videoPlayerState.collectAsState()
    val isLandscape by viewModel.isLandscape.collectAsState()

    val context = LocalContext.current

    // Register Gallery/Storage picker contracts
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            // Save selected video path
            viewModel.selectVideo(uri.toString())
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(16.dp)
        ) {
            Text(
                text = "ভিডিও বাইপাস পোর্টাল (Media Portal)",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextLight,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            Text(
                text = "ক্যামেরার জায়গায় যে ভিডিওটি চালাতে চান তা এখান থেকে সিলেক্ট করুন। নির্বাচিত ভিডিওর অনুপাত (Aspect Ratio) ফিল্টারিং করতে পারেন।",
                fontSize = 13.sp,
                color = TextMuted,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Select block
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Button(
                    onClick = { galleryLauncher.launch("video/*") },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentNeoBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("select_gallery_video_btn")
                ) {
                    Icon(Icons.Default.PhotoAlbum, contentDescription = null, tint = Color.Black)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("গ্যালারি থেকে সিলেক্ট করুন", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                // Presets dropdown/selector helper for instantaneous click-and-run sandbox tests
                Button(
                    onClick = {
                        // Select a template remote video to run out of the box
                        viewModel.selectVideo(STAGE_FALLBACK_VIDEOS[0])
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentNeonPurple),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(0.8f)
                        .height(50.dp)
                        .testTag("load_fallback_video_btn")
                ) {
                    Icon(Icons.Default.PlayCircleFilled, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ডিমো ভিডিও লোড", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }

            if (!selectedVideo.isNullOrBlank()) {
                // Interactive Sandbox Video Monitor Panel
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardBg),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                        ) {
                            Text("মিডিয়া প্লেয়ার কন্টেইনার", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextLight)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(AccentNeoBlue.copy(0.12f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(playerState.uppercase(), color = AccentNeoBlue, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Display aspect-ratio responsive video wrapper layout
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.Black),
                            contentAlignment = Alignment.Center
                        ) {
                            VideoViewNativeWrapper(
                                uriString = selectedVideo!!,
                                scaleType = scaleType,
                                isPlaying = playerState == "Playing",
                                isLandscape = isLandscape,
                                modifier = Modifier.fillMaxSize()
                            )

                            // Play pause helper overlay indicator
                            if (playerState != "Playing") {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(0.6f))
                                        .clickable { viewModel.setVideoState("Playing") },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = AccentNeonGreen, modifier = Modifier.size(34.dp))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Controls Panel: Play, Pause, Stop + Rotation
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                PlaybackControlBtn(Icons.Default.PlayArrow, "চালান", playerState == "Playing") { viewModel.setVideoState("Playing") }
                                PlaybackControlBtn(Icons.Default.Pause, "বিরতি", playerState == "Paused") { viewModel.setVideoState("Paused") }
                                PlaybackControlBtn(Icons.Default.Stop, "বন্ধ", playerState == "Stopped") { viewModel.setVideoState("Stopped") }
                            }

                            // Orientation Swap
                            IconButton(
                                onClick = { viewModel.toggleOrientation() },
                                colors = IconButtonDefaults.iconButtonColors(containerColor = AccentNeonPurple.copy(0.15f), contentColor = AccentNeonPurple)
                            ) {
                                Icon(
                                    imageVector = if (isLandscape) Icons.Default.ScreenRotation else Icons.Default.ScreenLockPortrait,
                                    contentDescription = "Rotate Player"
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Layout Scaling Options Row: Fit Screen, Fill Screen, Center Crop, Zoom
                        Text("স্কেলিং ও আসপেক্ট রেশিও কনফিগারেশন:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextLight, modifier = Modifier.padding(bottom = 6.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            ScalingOptionBtn("Fit Screen", scaleType == "Fit") { viewModel.setVideoScaleType("Fit") }
                            ScalingOptionBtn("Fill Screen", scaleType == "Fill") { viewModel.setVideoScaleType("Fill") }
                            ScalingOptionBtn("Center Crop", scaleType == "CenterCrop") { viewModel.setVideoScaleType("CenterCrop") }
                            ScalingOptionBtn("Zoom x1.3", scaleType == "Zoom") { viewModel.setVideoScaleType("Zoom") }
                        }
                    }
                }
            } else {
                // Empty State
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardBg),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Icon(Icons.Default.MovieFilter, contentDescription = null, tint = AccentNeonPurple, modifier = Modifier.size(64.dp))
                            Spacer(modifier = Modifier.height(14.dp))
                            Text("ভিডিও নির্বাচিত নেই", color = TextLight, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "গ্যালারি থেকে কোনো ভিডিও নির্বাচন করা হয়নি। লাইভ ক্যামেরা রুট করতে ভিডিও নির্বাচন করুন। অথবা উপরে ডানপাশের 'ডিমো ভিডিও লোড' বাটনে ক্লিক করে তাত্ক্ষণিক টেস্ট করুন।",
                                color = TextMuted,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlaybackControlBtn(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tooltip: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (active) AccentNeonGreen else Color.Black.copy(0.4f))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(imageVector = icon, contentDescription = tooltip, tint = if (active) Color.Black else TextLight, modifier = Modifier.size(16.dp))
            Text(tooltip, color = if (active) Color.Black else TextLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ScalingOptionBtn(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (isSelected) AccentNeoBlue else Color.Black.copy(0.3f))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(label, color = if (isSelected) Color.Black else TextLight, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}


// ==========================================
// 6. SETTINGS SCREEN
// ==========================================
@Composable
fun SettingsScreen(
    viewModel: ClonerViewModel
) {
    val settings by viewModel.settings.collectAsState()
    var showDialogCon by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "সেটিংস প্যানেল",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextLight,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            // Category 1: Performance Tuning
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBg),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("পারফরম্যান্স ও রিসোর্স কন্ট্রোল", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AccentNeoBlue)
                    Divider(color = Color.White.copy(0.06f))

                    CardSwitchRow(
                        title = "হার্ডওয়্যার থ্রটল নিষ্ক্রিয় (No throttle)",
                        subtitle = "এমুলেশন স্পিড বুস্ট হবে কিন্তু চার্জ বেশি লাগতে পারে",
                        checked = settings.disableFauxHardwareThrottle
                    ) {
                        viewModel.saveAppSettings(it, settings.lowResourceMode, settings.experimentalVMAccelerator, settings.sandboxLoggingVerbose)
                    }

                    CardSwitchRow(
                        title = "লোয়ার রিসোর্স মুড (Low Resource Mode)",
                        subtitle = "ব্যাকগ্রাউন্ড প্রসেস রিলিজ করবে ও কম র‍্যাম ব্যবহার করবে",
                        checked = settings.lowResourceMode
                    ) {
                        viewModel.saveAppSettings(settings.disableFauxHardwareThrottle, it, settings.experimentalVMAccelerator, settings.sandboxLoggingVerbose)
                    }

                    CardSwitchRow(
                        title = "এক্সপেরিমেন্টাল VM JIT ত্বরণকারী",
                        subtitle = "স্যান্ডবক্স অ্যাপ্লিকেশন লাঞ্চিং স্পিড ৩০% বৃদ্ধি হবে",
                        checked = settings.experimentalVMAccelerator
                    ) {
                        viewModel.saveAppSettings(settings.disableFauxHardwareThrottle, settings.lowResourceMode, it, settings.sandboxLoggingVerbose)
                    }
                }
            }

            // Category 2: Log System
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBg),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("ডিসপ্লে ও ভারবোস লগ সিস্টেম", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AccentNeonPurple)
                    Divider(color = Color.White.copy(0.06f))

                    CardSwitchRow(
                        title = "ভারবোস স্যান্ডবক্স লগিং সিস্টেম (Logging)",
                        subtitle = "কন্সোল উইন্ডোতে অত্যন্ত বিস্তারিত মাউন্ট এবং হুকিং ট্রেইল দেখাবে",
                        checked = settings.sandboxLoggingVerbose
                    ) {
                        viewModel.saveAppSettings(settings.disableFauxHardwareThrottle, settings.lowResourceMode, settings.experimentalVMAccelerator, it)
                    }
                }
            }

            // Category 3: System Cleanups (Dangerous Area)
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBg),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color.Red.copy(0.4f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("ডেঞ্জার জোন (Dangerous Area)", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Red)
                    Divider(color = Color.White.copy(0.06f))
                    Text(
                        "নিচের বাটনে ক্লিক করলে আপনার তৈরি করা সকল স্যান্ডবক্স অ্যাপের ইন্টারনাল ডাটা, মিডিয়া সেটিংস এবং আইসোলেশন ও ডিরেক্টরি পার্মানেন্টলি ডিলিট হয়ে যাবে।",
                        fontSize = 12.sp,
                        color = TextMuted,
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = { showDialogCon = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().testTag("reset_all_data_btn")
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("সব স্যান্ডবক্স ডাটা রিসেট করুন", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }

        // Safety clear popup
        if (showDialogCon) {
            AlertDialog(
                onDismissRequest = { showDialogCon = false },
                containerColor = CardBg,
                titleContentColor = TextLight,
                textContentColor = TextLight,
                title = { Text("আপনি কি নিশ্চিত?") },
                text = { Text("স্যান্ডবক্স ডিরেক্টরি এবং সব ক্লোন প্রোফাইল স্থায়ীভাবে মুছে যাবে। এটি আর ফিরিয়ে আনা যাবে না।") },
                confirmButton = {
                    Button(
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                        modifier = Modifier.testTag("confirm_reset_btn"),
                        onClick = {
                            viewModel.clearAllSandboxData()
                            showDialogCon = false
                        }
                    ) {
                        Text("নিশ্চিত মুছুন", color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDialogCon = false }, colors = ButtonDefaults.textButtonColors(contentColor = TextMuted)) {
                        Text("বাতিল")
                    }
                }
            )
        }
    }
}

@Composable
fun CardSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextLight)
            Text(subtitle, fontSize = 11.sp, color = TextMuted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = AccentNeoBlue,
                checkedTrackColor = AccentNeoBlue.copy(alpha = 0.5f),
                uncheckedThumbColor = TextMuted,
                uncheckedTrackColor = Color.Black.copy(0.3f)
            )
        )
    }
}


// ==========================================
// 7. ABOUT SCREEN
// ==========================================
@Composable
fun AboutScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "প্রজেক্ট পরিচিতি (About)",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextLight,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            // Category 1: Student details
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBg),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("কলেজ প্রজেক্ট পরিচিতি", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AccentNeoBlue)
                    Divider(color = Color.White.copy(0.06f))

                    StudentLabel("প্রজেক্টের নাম", "Android App Cloner with Camera Bypass (Sandbox Emulator)")
                    StudentLabel("কোর্স / সাবজেক্ট", "Advanced Android Application Development")
                    StudentLabel("ইনস্টিটিউট", "Computer Science, Technical Engineering College")
                    StudentLabel("ব্যাচ / সেশন", "2023-2026 Batch")
                    StudentLabel("শিক্ষার্থীর ইমেইল", "gurumusic120@gmail.com")
                }
            }

            // Category 2: Technical architecture overview
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBg),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("সফ্টওয়্যার আর্কিটেকচার বিবরণ", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AccentNeonPurple)
                    Divider(color = Color.White.copy(0.06f))

                    ArchitectureBullet(
                        "১. ফাইল আইসোলেশন ও স্যান্ডবক্সিং",
                        "এপ্লিকেশনের নিজস্ব ডিরেক্টরিতে (/data/user/0/<package_name>/sandbox_space) সম্পূর্ণ আলাদা এবং আইসোলেটেড ফাইল সিস্টেম, প্রেফারেন্স ও ডাটাবেস সাব-ট্রি গঠন করা হয়। ক্লোন করা প্রতিটি অ্যাপ এই আইসোলেটেড পাথে রান করে।"
                    )
                    ArchitectureBullet(
                        "২. ক্যামেরা বাইপাস হুকিং লাইভ এপিআই (Camera Bypass)",
                        "স্যান্ডবক্সড কন্টেইনার চালনার সময় android.hardware.Camera এপিআই এর কোয়েরি কল ও বাফারস গুলোকে ইন্টারসেপ্ট (Hook) করা হয় এবং তা ইন্টারনাল সিলেক্টেড গ্যালারি ভিডিওর সাথে রুট করা হয়।"
                    )
                    ArchitectureBullet(
                        "৩. মাল্টিপাল প্রোফাইল সিস্টেম",
                        "অ্যান্ড্রয়েড লিনাক্স নেমস্পেস স্ট্রাকচার সিমুলেট করে আলাদা আলাদা ভার্চুয়াল প্রোফাইল তৈরি করা হয়, ফলে একই অ্যাপের মাল্টিপল কপি ও ডাটা সিঙ্ক আলাদা চলে।"
                    )
                }
            }
        }
    }
}

@Composable
fun StudentLabel(label: String, value: String) {
    Column {
        Text(label, fontSize = 11.sp, color = TextMuted)
        Text(value, fontSize = 14.sp, color = TextLight, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun ArchitectureBullet(title: String, text: String) {
    Column {
        Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextLight)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text, fontSize = 12.sp, color = TextMuted, lineHeight = 18.sp)
    }
}
