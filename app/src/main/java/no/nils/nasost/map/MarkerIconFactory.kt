package no.nils.nasost.map

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import no.nils.nasost.data.PostCategory

object MarkerIconFactory {
    fun createPostIcon(context: Context, category: PostCategory): Drawable {
        val density = context.resources.displayMetrics.density
        val sizePx = (34 * density).toInt()
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val fillColor = when (category) {
            PostCategory.POST -> Color.rgb(217, 119, 36)          // Hunter orange
            PostCategory.SKUDDPLASS -> Color.rgb(185, 28, 28)     // Deep red
            PostCategory.SIKKERHETSSONE -> Color.rgb(220, 38, 38) // Red
            PostCategory.GRENSE -> Color.rgb(21, 128, 61)         // Forest green
            PostCategory.OBSERVASJON -> Color.rgb(126, 34, 206)   // Purple
            PostCategory.PARKERING -> Color.rgb(29, 78, 216)      // Blue
        }

        val letter = when (category) {
            PostCategory.POST -> "P"
            PostCategory.SKUDDPLASS -> "S"
            PostCategory.SIKKERHETSSONE -> "!"
            PostCategory.GRENSE -> "G"
            PostCategory.OBSERVASJON -> "O"
            PostCategory.PARKERING -> "B"
        }

        val cx = sizePx / 2f
        val cy = sizePx / 2f
        val radius = sizePx * 0.42f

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
            textSize = sizePx * 0.45f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }

        canvas.drawCircle(cx, cy, radius + 2.5f * density, borderPaint)
        canvas.drawCircle(cx, cy, radius, fillPaint)
        val textY = cy - (textPaint.descent() + textPaint.ascent()) / 2f
        canvas.drawText(letter, cx, textY, textPaint)

        return BitmapDrawable(context.resources, bitmap)
    }

    fun createTeamMemberIcon(context: Context, name: String): Drawable {
        val density = context.resources.displayMetrics.density
        val sizePx = (38 * density).toInt()
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val initials = name.trim()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .take(2)
            .map { it.first().uppercaseChar() }
            .joinToString("")
            .ifBlank { "J" }

        val cx = sizePx / 2f
        val cy = sizePx / 2f
        val radius = sizePx * 0.40f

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
            textSize = sizePx * 0.36f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        val activeDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(34, 197, 94)
            style = Paint.Style.FILL
        }

        canvas.drawCircle(cx, cy, radius + 2.5f * density, borderPaint)
        canvas.drawCircle(cx, cy, radius, fillPaint)
        val textY = cy - (textPaint.descent() + textPaint.ascent()) / 2f
        canvas.drawText(initials, cx, textY, textPaint)

        // Green active indicator dot at top-right
        val dotR = sizePx * 0.13f
        canvas.drawCircle(cx + radius * 0.72f, cy - radius * 0.72f, dotR + 1.5f * density, borderPaint)
        canvas.drawCircle(cx + radius * 0.72f, cy - radius * 0.72f, dotR, activeDotPaint)

        return BitmapDrawable(context.resources, bitmap)
    }
}
