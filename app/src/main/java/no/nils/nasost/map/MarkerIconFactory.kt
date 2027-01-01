package no.nils.nasost.map

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import no.nils.nasost.data.PostCategory

object MarkerIconFactory {
    fun createPostIcon(
        context: Context,
        category: PostCategory,
        label: String? = null,
    ): Drawable {
        val density = context.resources.displayMetrics.density
        val circleSize = (32 * density).toInt()

        val fillColor = when (category) {
            PostCategory.POST -> Color.rgb(217, 119, 36)
            PostCategory.SKUDDPLASS -> Color.rgb(185, 28, 28)
            PostCategory.VILT_OBSERERT -> Color.rgb(217, 119, 6)
            PostCategory.VILT_SKUTT -> Color.rgb(127, 29, 29)
            PostCategory.ROVDYR -> Color.rgb(190, 24, 93)
            PostCategory.SIKKERHETSSONE -> Color.rgb(220, 38, 38)
            PostCategory.GRENSE -> Color.rgb(21, 128, 61)
            PostCategory.OBSERVASJON -> Color.rgb(126, 34, 206)
            PostCategory.PARKERING -> Color.rgb(29, 78, 216)
        }

        val letter = when (category) {
            PostCategory.POST -> "P"
            PostCategory.SKUDDPLASS -> "S"
            PostCategory.VILT_OBSERERT -> "V"
            PostCategory.VILT_SKUTT -> "X"
            PostCategory.ROVDYR -> "U"
            PostCategory.SIKKERHETSSONE -> "!"
            PostCategory.GRENSE -> "G"
            PostCategory.OBSERVASJON -> "O"
            PostCategory.PARKERING -> "B"
        }

        val cleanLabel = label?.trim()?.take(18).orEmpty()
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 11f * density
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        val labelWidth = if (cleanLabel.isNotEmpty()) {
            (labelPaint.measureText(cleanLabel) + 12f * density).toInt()
        } else {
            0
        }
        val labelHeight = if (cleanLabel.isNotEmpty()) (18f * density).toInt() else 0
        val width = maxOf(circleSize, labelWidth)
        val height = circleSize + if (labelHeight > 0) labelHeight + (3 * density).toInt() else 0

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val cx = width / 2f
        val cy = circleSize / 2f
        val radius = circleSize * 0.40f

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = fillColor
            style = Paint.Style.FILL
        }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = circleSize * 0.44f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }

        canvas.drawCircle(cx, cy, radius + 2f * density, borderPaint)
        canvas.drawCircle(cx, cy, radius, fillPaint)
        val textY = cy - (textPaint.descent() + textPaint.ascent()) / 2f
        canvas.drawText(letter, cx, textY, textPaint)

        if (cleanLabel.isNotEmpty()) {
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(215, 17, 24, 39)
                style = Paint.Style.FILL
            }
            val top = circleSize + 2f * density
            val rect = RectF(
                cx - labelWidth / 2f,
                top,
                cx + labelWidth / 2f,
                top + labelHeight,
            )
            canvas.drawRoundRect(rect, 6f * density, 6f * density, bgPaint)
            val ly = rect.centerY() - (labelPaint.descent() + labelPaint.ascent()) / 2f
            canvas.drawText(cleanLabel, cx, ly, labelPaint)
        }

        return BitmapDrawable(context.resources, bitmap)
    }

    fun createTeamMemberIcon(
        context: Context,
        name: String,
        showLabel: Boolean = true,
        status: String = "På post",
    ): Drawable {
        val density = context.resources.displayMetrics.density
        val circleSize = (36 * density).toInt()

        val initials = name.trim()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .take(2)
            .map { it.first().uppercaseChar() }
            .joinToString("")
            .ifBlank { "J" }

        val cleanLabel = if (showLabel) name.trim().take(16) else ""
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 11f * density
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        val labelWidth = if (cleanLabel.isNotEmpty()) {
            (labelPaint.measureText(cleanLabel) + 12f * density).toInt()
        } else {
            0
        }
        val labelHeight = if (cleanLabel.isNotEmpty()) (18f * density).toInt() else 0
        val width = maxOf(circleSize, labelWidth)
        val height = circleSize + if (labelHeight > 0) labelHeight + (3 * density).toInt() else 0

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val cx = width / 2f
        val cy = circleSize / 2f
        val radius = circleSize * 0.39f

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(30, 41, 59)
            style = Paint.Style.FILL
        }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = circleSize * 0.35f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        val activeDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = when {
                status.contains("los", ignoreCase = true) -> Color.rgb(245, 158, 11)
                status.contains("ferdig", ignoreCase = true) || status.contains("pause", ignoreCase = true) -> Color.rgb(156, 163, 175)
                else -> Color.rgb(34, 197, 94)
            }
            style = Paint.Style.FILL
        }

        canvas.drawCircle(cx, cy, radius + 2.5f * density, borderPaint)
        canvas.drawCircle(cx, cy, radius, fillPaint)
        val textY = cy - (textPaint.descent() + textPaint.ascent()) / 2f
        canvas.drawText(initials, cx, textY, textPaint)

        val dotR = circleSize * 0.13f
        canvas.drawCircle(cx + radius * 0.72f, cy - radius * 0.72f, dotR + 1.5f * density, borderPaint)
        canvas.drawCircle(cx + radius * 0.72f, cy - radius * 0.72f, dotR, activeDotPaint)

        if (cleanLabel.isNotEmpty()) {
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(215, 17, 24, 39)
                style = Paint.Style.FILL
            }
            val top = circleSize + 2f * density
            val rect = RectF(
                cx - labelWidth / 2f,
                top,
                cx + labelWidth / 2f,
                top + labelHeight,
            )
            canvas.drawRoundRect(rect, 6f * density, 6f * density, bgPaint)
            val ly = rect.centerY() - (labelPaint.descent() + labelPaint.ascent()) / 2f
            canvas.drawText(cleanLabel, cx, ly, labelPaint)
        }

        return BitmapDrawable(context.resources, bitmap)
    }

    fun createDogIcon(
        context: Context,
        name: String,
        isInLos: Boolean,
        showLabel: Boolean = true,
    ): Drawable {
        val density = context.resources.displayMetrics.density
        val circleSize = (36 * density).toInt()
        val cleanLabel = if (showLabel) name.trim().take(16) else ""
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 11f * density
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        val labelWidth = if (cleanLabel.isNotEmpty()) (labelPaint.measureText(cleanLabel) + 12f * density).toInt() else 0
        val labelHeight = if (cleanLabel.isNotEmpty()) (18f * density).toInt() else 0
        val width = maxOf(circleSize, labelWidth)
        val height = circleSize + if (labelHeight > 0) labelHeight + (3 * density).toInt() else 0

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val cx = width / 2f
        val cy = circleSize / 2f
        val radius = circleSize * 0.39f

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; style = Paint.Style.FILL }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isInLos) Color.rgb(220, 38, 38) else Color.rgb(37, 99, 235)
            style = Paint.Style.FILL
        }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = circleSize * 0.40f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }

        canvas.drawCircle(cx, cy, radius + 2.5f * density, borderPaint)
        canvas.drawCircle(cx, cy, radius, fillPaint)
        val textY = cy - (textPaint.descent() + textPaint.ascent()) / 2f
        canvas.drawText("H", cx, textY, textPaint)

        if (cleanLabel.isNotEmpty()) {
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(215, 17, 24, 39); style = Paint.Style.FILL }
            val top = circleSize + 2f * density
            val rect = RectF(cx - labelWidth / 2f, top, cx + labelWidth / 2f, top + labelHeight)
            canvas.drawRoundRect(rect, 6f * density, 6f * density, bgPaint)
            val ly = rect.centerY() - (labelPaint.descent() + labelPaint.ascent()) / 2f
            canvas.drawText(cleanLabel, cx, ly, labelPaint)
        }
        return BitmapDrawable(context.resources, bitmap)
    }

    fun createPlaceLabelIcon(
        context: Context,
        name: String,
        isHighlighted: Boolean = false,
    ): BitmapDrawable {
        val density = context.resources.displayMetrics.density
        val clean = name.trim().take(24)
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isHighlighted) Color.rgb(250, 204, 21) else Color.rgb(20, 32, 24)
            textSize = 11f * density
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isHighlighted) Color.rgb(16, 24, 18) else Color.argb(235, 255, 255, 255)
            textSize = 11f * density
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
            style = Paint.Style.STROKE
            strokeWidth = 3.2f * density
            strokeJoin = Paint.Join.ROUND
        }
        val width = (textPaint.measureText(clean) + 10f * density).toInt().coerceAtLeast(24)
        val height = (18f * density).toInt()
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val cx = width / 2f
        val cy = height / 2f - (textPaint.descent() + textPaint.ascent()) / 2f
        canvas.drawText(clean, cx, cy, haloPaint)
        canvas.drawText(clean, cx, cy, textPaint)
        return BitmapDrawable(context.resources, bitmap)
    }

    fun createDistanceRingLabelIcon(
        context: Context,
        label: String,
    ): BitmapDrawable {
        val density = context.resources.displayMetrics.density
        val clean = label.trim()
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 11f * density
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(16, 24, 18)
            textSize = 11f * density
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
            style = Paint.Style.STROKE
            strokeWidth = 3.6f * density
            strokeJoin = Paint.Join.ROUND
        }
        val width = (textPaint.measureText(clean) + 12f * density).toInt().coerceAtLeast(36)
        val height = (18f * density).toInt()
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val cx = width / 2f
        val cy = height / 2f - (textPaint.descent() + textPaint.ascent()) / 2f
        canvas.drawText(clean, cx, cy, haloPaint)
        canvas.drawText(clean, cx, cy, textPaint)
        return BitmapDrawable(context.resources, bitmap)
    }
}
