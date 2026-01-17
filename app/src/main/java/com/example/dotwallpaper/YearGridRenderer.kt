package com.example.dotwallpaper

import android.graphics.*
import java.time.LocalDate

object YearGridRenderer {

    fun draw(
        canvas: Canvas,
        width: Int,
        height: Int,
        showPercentage: Boolean,
        showGlow: Boolean,
        showPulse: Boolean,
        showMonthRing: Boolean
    ) {
        canvas.drawColor(Color.BLACK)

        val today = LocalDate.now()
        val dayOfYear = today.dayOfYear
        val totalDays = if (today.isLeapYear) 366 else 365
        val progressPercent = (dayOfYear * 100) / totalDays

        // Grid config
        val columns = 15
        val dotRadius = 13f
        val spacing = 28f
        val startY = height * 0.3f

        val gridWidth =
            columns * dotRadius * 2 + (columns - 1) * spacing
        val startX = (width - gridWidth) / 2f

        val todayColor = Color.parseColor("#6FAF85") // rich but calm green

        val pulsePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = Color.parseColor("#66FFFFFF")
        }

        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = todayColor
            setShadowLayer(
                18f,
                0f,
                0f,
                Color.parseColor("#886FAF85")
            )
        }

        val monthRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = Color.parseColor("#66FFFFFF")
        }

        for (i in 0 until totalDays) {
            val row = i / columns
            val col = i % columns

            val cx = startX + col * (dotRadius * 2 + spacing) + dotRadius
            val cy = startY + row * (dotRadius * 2 + spacing) + dotRadius

            val date = LocalDate.ofYearDay(today.year, i + 1)
            val isToday = i == dayOfYear - 1
            val isMonthStart = date.dayOfMonth == 1

            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = when {
                    isToday -> todayColor
                    i < dayOfYear -> seasonalColor(date)
                    else -> Color.parseColor("#505050")
                }
                alpha = if (i < dayOfYear) 215 else 170
            }

            val radius = when {
                isToday -> dotRadius * 1.4f
                isMonthStart -> dotRadius * 1.25f
                else -> dotRadius
            }

            if (isToday && showGlow) {
                canvas.drawCircle(cx, cy, radius + 2f, glowPaint)
            }

            canvas.drawCircle(cx, cy, radius, paint)

            if (isMonthStart && showMonthRing && !isToday && i < dayOfYear) {
                canvas.drawCircle(cx, cy, radius + 4f, monthRingPaint)
            }

            if (isToday && showPulse) {
                canvas.drawCircle(cx, cy, radius + 8f, pulsePaint)
            }
        }

        if (showPercentage) {
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#EEFFFFFF")
                textSize = 42f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.DEFAULT_BOLD
            }

            canvas.drawText(
                "$progressPercent% of year completed",
                width / 2f,
                height - 80f,
                textPaint
            )
        }
    }

    private fun seasonalColor(date: LocalDate): Int =
        when (date.monthValue) {
            12, 1, 2 -> Color.parseColor("#6B8FC9") // winter blue
            3, 4, 5 -> Color.parseColor("#7FB77E") // spring green
            6, 7, 8 -> Color.parseColor("#D1A15F") // summer amber
            else -> Color.parseColor("#B76A6A")    // autumn red
        }
}
