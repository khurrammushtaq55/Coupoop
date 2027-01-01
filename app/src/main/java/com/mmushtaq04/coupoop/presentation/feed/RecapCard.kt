package com.mmushtaq04.coupoop.presentation.feed

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import androidx.core.graphics.createBitmap

fun generateWeeklyRecapBitmap(
    context: Context,
    weeklyCount: Int,
    streakDays: Int,
    title: String = "Weekly Recap 💩"
): Bitmap {
    val width = 1080
    val height = 1080
    val bm = createBitmap(width, height)
    val canvas = Canvas(bm)

    // Background Gradient (Coral to Amber)
    val backgroundShader = LinearGradient(
        0f, 0f, width.toFloat(), height.toFloat(),
        intArrayOf(Color.parseColor("#FF6B4A"), Color.parseColor("#FF9E4A"), Color.parseColor("#FFC24B")),
        null,
        Shader.TileMode.CLAMP
    )
    val bgPaint = Paint().apply {
        shader = backgroundShader
        isAntiAlias = true
    }
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

    // White Inner Card
    val cardMargin = 60f
    val cardRect = RectF(cardMargin, cardMargin, width - cardMargin, height - cardMargin)
    val cardPaint = Paint().apply {
        color = Color.WHITE
        isAntiAlias = true
    }
    canvas.drawRoundRect(cardRect, 48f, 48f, cardPaint)

    // Title Paint
    val titlePaint = Paint().apply {
        color = Color.parseColor("#2B2320")
        textSize = 72f
        isAntiAlias = true
        isFakeBoldText = true
    }
    canvas.drawText("Coupoop ✨", 120f, 180f, titlePaint)

    val subtitlePaint = Paint().apply {
        color = Color.parseColor("#FF6B4A")
        textSize = 54f
        isAntiAlias = true
        isFakeBoldText = true
    }
    canvas.drawText(title, 120f, 260f, subtitlePaint)

    // Main Stat
    val statNumberPaint = Paint().apply {
        color = Color.parseColor("#FF6B4A")
        textSize = 140f
        isAntiAlias = true
        isFakeBoldText = true
    }
    canvas.drawText("$weeklyCount 💩", 120f, 480f, statNumberPaint)

    val statLabelPaint = Paint().apply {
        color = Color.parseColor("#8A7C74")
        textSize = 48f
        isAntiAlias = true
    }
    val timesLabel = if (weeklyCount == 1) "time logged this week" else "times logged this week"
    canvas.drawText(timesLabel, 120f, 560f, statLabelPaint)

    // Streak Stat
    val streakPaint = Paint().apply {
        color = Color.parseColor("#2AB6A6")
        textSize = 64f
        isAntiAlias = true
        isFakeBoldText = true
    }
    val streakText = "🔥 $streakDays Day Sync Streak"
    canvas.drawText(streakText, 120f, 720f, streakPaint)

    // Footer
    val footerPaint = Paint().apply {
        color = Color.parseColor("#8A7C74")
        textSize = 36f
        isAntiAlias = true
    }
    canvas.drawText("Logged together on Coupoop 💌", 120f, 920f, footerPaint)

    return bm
}
