package com.example.dotwallpaper

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.work.Worker
import androidx.work.WorkerParameters
import java.time.LocalDate

class WallpaperWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {

        val prefs = applicationContext
            .getSharedPreferences("dot_wallpaper", Context.MODE_PRIVATE)

        val today = LocalDate.now().dayOfYear
        val lastDay = prefs.getInt("last_day_of_year", -1)

        if (today == lastDay) return Result.success()

        val width = 1080
        val height = 2400

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        YearGridRenderer.draw(
            canvas,
            width,
            height,
            showPercentage = true,
            showGlow = true,
            showPulse = true,
            showMonthRing = true
        )

        WallpaperManager.getInstance(applicationContext).setBitmap(
            bitmap,
            null,
            true,
            WallpaperManager.FLAG_LOCK
        )

        prefs.edit().putInt("last_day_of_year", today).apply()

        return Result.success()
    }
}
