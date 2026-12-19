package io.github.mcristoni.liftoff

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import kotlin.random.Random

/**
 * Draws a simple space scene to stand in for article photos in screenshots,
 * so the README images don't depend on anybody else's pictures.
 */
internal fun spaceArt(seed: Int, width: Int = 1200, height: Int = 675): Bitmap {
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val random = Random(seed)
    val palette = palettes[seed % palettes.size]

    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    paint.shader = LinearGradient(0f, 0f, 0f, height.toFloat(), palette.top, palette.bottom, Shader.TileMode.CLAMP)
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
    paint.shader = null

    repeat(220) {
        paint.color = Color.argb(random.nextInt(90, 255), 255, 255, 255)
        canvas.drawCircle(random.nextFloat() * width, random.nextFloat() * height, random.nextFloat() * 2.4f + 0.4f, paint)
    }

    val radius = height * (0.28f + random.nextFloat() * 0.18f)
    val cx = width * (0.25f + random.nextFloat() * 0.5f)
    val cy = height * (0.35f + random.nextFloat() * 0.4f)
    paint.shader =
        RadialGradient(
            cx - radius * 0.4f,
            cy - radius * 0.4f,
            radius * 1.6f,
            palette.planetLight,
            palette.planetDark,
            Shader.TileMode.CLAMP,
        )
    canvas.drawCircle(cx, cy, radius, paint)
    paint.shader = null

    if (seed % 2 == 1) {
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = radius * 0.06f
        paint.color = Color.argb(170, 255, 214, 170)
        canvas.save()
        canvas.rotate(-18f, cx, cy)
        canvas.drawOval(cx - radius * 1.7f, cy - radius * 0.35f, cx + radius * 1.7f, cy + radius * 0.35f, paint)
        canvas.restore()
        paint.style = Paint.Style.FILL
    }
    return bitmap
}

private data class Palette(val top: Int, val bottom: Int, val planetLight: Int, val planetDark: Int)

private val palettes = listOf(
    Palette(0xFF050814.toInt(), 0xFF1B2A55.toInt(), 0xFFFFC58F.toInt(), 0xFF6B2A10.toInt()),
    Palette(0xFF0B0716.toInt(), 0xFF3A1D4F.toInt(), 0xFFB9D3FF.toInt(), 0xFF1D3A78.toInt()),
    Palette(0xFF02060C.toInt(), 0xFF0F3442.toInt(), 0xFFE5E9EF.toInt(), 0xFF4A505C.toInt()),
    Palette(0xFF070A12.toInt(), 0xFF2B1A12.toInt(), 0xFF9FE0C8.toInt(), 0xFF135447.toInt()),
)
