package com.example.dotwallpaper

import android.app.WallpaperManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.work.*
import java.util.concurrent.TimeUnit
import androidx.compose.foundation.shape.RoundedCornerShape


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            // ---------- USER STATE ----------
            var wallpaperWidth by remember { mutableStateOf(1080) }
            var wallpaperHeight by remember { mutableStateOf(2400) }

            var showPercentage by remember { mutableStateOf(true) }
            var showGlow by remember { mutableStateOf(true) }
            var showPulse by remember { mutableStateOf(true) }
            var showMonthRing by remember { mutableStateOf(true) }

            var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }

            // ---------- PREVIEW UPDATE ----------
            LaunchedEffect(
                wallpaperWidth,
                wallpaperHeight,
                showPercentage,
                showGlow,
                showPulse,
                showMonthRing
            ) {
                previewBitmap = generateWallpaperBitmap(
                    wallpaperWidth,
                    wallpaperHeight,
                    showPercentage,
                    showGlow,
                    showPulse,
                    showMonthRing
                )
            }

            Box(modifier = Modifier.fillMaxSize()) {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 88.dp) // space for bottom bar
                ) {

                    // ---------- PREVIEW ----------
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(12.dp),
                        shape = RoundedCornerShape(20.dp),
                        elevation = CardDefaults.cardElevation(8.dp)
                    ) {
                        previewBitmap?.let {
                            Image(
                                bitmap = it.asImageBitmap(),
                                contentDescription = "Wallpaper Preview",
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    // ---------- RESOLUTION CARD ----------
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "Resolution",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Spacer(Modifier.height(8.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                ResolutionField("Width", wallpaperWidth) {
                                    wallpaperWidth = it
                                }
                                ResolutionField("Height", wallpaperHeight) {
                                    wallpaperHeight = it
                                }
                            }

                            Spacer(Modifier.height(8.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                PresetButton("1080×2400") {
                                    wallpaperWidth = 1080
                                    wallpaperHeight = 2400
                                }
                                PresetButton("1440×3200") {
                                    wallpaperWidth = 1440
                                    wallpaperHeight = 3200
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // ---------- APPEARANCE CARD ----------
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "Appearance",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Spacer(Modifier.height(12.dp))

                            ToggleRow("Show Percentage", showPercentage) {
                                showPercentage = it
                            }
                            ToggleRow("Today Glow", showGlow) {
                                showGlow = it
                            }
                            ToggleRow("Today Pulse Ring", showPulse) {
                                showPulse = it
                            }
                            ToggleRow("Month Start Ring", showMonthRing) {
                                showMonthRing = it
                            }
                        }
                    }
                }

                // ---------- STICKY APPLY BAR ----------
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth(),
                    tonalElevation = 6.dp
                ) {
                    Button(
                        onClick = {
                            previewBitmap?.let {
                                WallpaperManager.getInstance(this@MainActivity)
                                    .setBitmap(
                                        it,
                                        null,
                                        true,
                                        WallpaperManager.FLAG_LOCK
                                    )
                            }
                            scheduleDailyUpdate()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Apply Lock Screen Wallpaper")
                    }
                }
            }
        }
    }

    // ---------- BITMAP ----------
    private fun generateWallpaperBitmap(
        width: Int,
        height: Int,
        showPercentage: Boolean,
        showGlow: Boolean,
        showPulse: Boolean,
        showMonthRing: Boolean
    ): Bitmap {

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        YearGridRenderer.draw(
            canvas,
            width,
            height,
            showPercentage,
            showGlow,
            showPulse,
            showMonthRing
        )

        return bitmap
    }

    private fun scheduleDailyUpdate() {
        val constraints = Constraints.Builder()
            .setRequiresBatteryNotLow(true)
            .build()

        val workRequest =
            PeriodicWorkRequestBuilder<WallpaperWorker>(1, TimeUnit.DAYS)
                .setConstraints(constraints)
                .build()

        WorkManager.getInstance(this)
            .enqueueUniquePeriodicWork(
                "daily_wallpaper",
                ExistingPeriodicWorkPolicy.UPDATE,
                workRequest
            )
    }
}

// ---------- UI HELPERS ----------

@Composable
fun ToggleRow(
    label: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
fun ResolutionField(
    label: String,
    value: Int,
    onChange: (Int) -> Unit
) {
    Column {
        Text(label)
        OutlinedTextField(
            value = value.toString(),
            onValueChange = { it.toIntOrNull()?.let(onChange) },
            singleLine = true,
            modifier = Modifier.width(140.dp)
        )
    }
}

@Composable
fun PresetButton(text: String, onClick: () -> Unit) {
    Button(onClick = onClick) {
        Text(text)
    }
}
