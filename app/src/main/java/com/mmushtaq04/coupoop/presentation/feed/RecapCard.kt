package com.mmushtaq04.coupoop.presentation.feed

import com.mmushtaq04.coupoop.presentation.common.PreviewBox
import com.mmushtaq04.coupoop.presentation.common.ThemePreviews
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import androidx.core.graphics.createBitmap
import com.mmushtaq04.coupoop.R

/** Draws the shareable 1080x1080 weekly recap in the app's colours. */
fun generateWeeklyRecapBitmap(context: Context, weeklyCount: Int, streakDays: Int): Bitmap {
    val bitmap = createBitmap(1080, 1080)
    val canvas = Canvas(bitmap)
    canvas.drawColor(Color.parseColor("#FF6B4A"))

    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFF8F1") }
    canvas.drawRoundRect(70f, 70f, 1010f, 1010f, 64f, 64f, paint)
    paint.textAlign = Paint.Align.CENTER

    fun line(text: String, y: Float, size: Float, colour: String, bold: Boolean = false) {
        paint.textSize = size
        paint.color = Color.parseColor(colour)
        paint.typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        val width = paint.measureText(text)
        if (width > 860f) paint.textSize = size * 860f / width
        canvas.drawText(text, 540f, y, paint)
    }

    line("💩", 250f, 120f, "#2B2320")
    line(context.getString(R.string.recap_title), 360f, 60f, "#B94A31", bold = true)
    line(weeklyCount.toString(), 620f, 240f, "#2B2320", bold = true)
    line(context.getString(R.string.recap_count_label), 710f, 48f, "#8A7C74")
    line(context.getString(R.string.recap_streak, streakDays), 850f, 56f, "#2B2320", bold = true)
    line(context.getString(R.string.app_name), 950f, 40f, "#B94A31")
    return bitmap
}

@ThemePreviews
@Composable
private fun RecapCardPreview() = PreviewBox {
    val bitmap = generateWeeklyRecapBitmap(LocalContext.current, weeklyCount = 17, streakDays = 12)
    Image(bitmap.asImageBitmap(), contentDescription = null)
}
