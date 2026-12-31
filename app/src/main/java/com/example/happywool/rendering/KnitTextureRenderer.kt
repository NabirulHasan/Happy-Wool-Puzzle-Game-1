package com.example.happywool.rendering

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

/**
 * Generates and caches a plush chunky repeating knit-stitch tile.
 * Uses Android BitmapShader so artwork fills render thick raised woolen V-stitches
 * at 60 FPS without per-frame bitmap allocations.
 */
object KnitTextureRenderer {

    private const val TILE_SIZE = 52
    private var neutralTile: Bitmap? = null
    private val colorTileCache = mutableMapOf<Int, BitmapShader>()

    private fun ensureNeutralTile(): Bitmap {
        neutralTile?.let { return it }
        val bmp = Bitmap.createBitmap(TILE_SIZE, TILE_SIZE, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val s = TILE_SIZE.toFloat()

        // Deep valley shadow separating adjacent yarn loops
        val crevicePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color(0x4623140A).toArgb()
            style = Paint.Style.STROKE
            strokeWidth = 5.4f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        // Soft mid-tone yarn twist shadow
        val darkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color(0x28000000).toArgb()
            style = Paint.Style.STROKE
            strokeWidth = 3.2f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        // Raised plump wool crest highlight
        val lightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color(0x56FFFFFF).toArgb()
            style = Paint.Style.STROKE
            strokeWidth = 3.8f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

        // Draw woven chunky V-stitch rows creating authentic thick knitted fabric
        val cols = 2
        val rows = 2
        val cellW = s / cols
        val cellH = s / rows
        for (r in 0..rows) {
            for (c in 0 until cols) {
                val x0 = c * cellW
                val y0 = (r - 0.5f) * cellH
                val midX = x0 + cellW * 0.5f

                // Outer valley crevice defining each V loop
                val valleyPath = Path().apply {
                    moveTo(x0 + 2.5f, y0 + 5f)
                    quadTo(x0 + cellW * 0.22f, y0 + cellH * 0.58f, midX - 1.5f, y0 + cellH - 1.2f)
                    moveTo(x0 + cellW - 2.5f, y0 + 5f)
                    quadTo(x0 + cellW * 0.78f, y0 + cellH * 0.58f, midX + 1.5f, y0 + cellH - 1.2f)
                }
                canvas.drawPath(valleyPath, crevicePaint)

                // Soft central twist line between the two V legs
                canvas.drawLine(midX, y0 + 3f, midX, y0 + cellH - 3f, darkPaint)

                // Plump sunlit yarn strand highlight along each V leg
                val hiPath = Path().apply {
                    moveTo(x0 + 6.5f, y0 + 4.5f)
                    quadTo(x0 + cellW * 0.29f, y0 + cellH * 0.48f, midX - 2.8f, y0 + cellH - 5.5f)
                    moveTo(x0 + cellW - 6.5f, y0 + 4.5f)
                    quadTo(x0 + cellW * 0.71f, y0 + cellH * 0.48f, midX + 2.8f, y0 + cellH - 5.5f)
                }
                canvas.drawPath(hiPath, lightPaint)
            }
        }
        neutralTile = bmp
        return bmp
    }

    fun shaderForColor(color: Color): BitmapShader {
        val key = color.toArgb()
        colorTileCache[key]?.let { return it }

        val bmp = Bitmap.createBitmap(TILE_SIZE, TILE_SIZE, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(key)
        canvas.drawBitmap(ensureNeutralTile(), 0f, 0f, null)
        val shader = BitmapShader(bmp, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)
        if (colorTileCache.size < 24) {
            colorTileCache[key] = shader
        }
        return shader
    }

    fun clearCache() {
        colorTileCache.clear()
        neutralTile = null
    }
}
