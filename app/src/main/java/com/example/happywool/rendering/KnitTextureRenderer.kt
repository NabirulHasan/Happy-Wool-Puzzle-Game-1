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
 * Generates and caches a small repeating procedural knit-stitch tile.
 * Uses Android BitmapShader so artwork fills render crisp knitted wool
 * at 60 FPS without per-frame bitmap allocations.
 */
object KnitTextureRenderer {

    private const val TILE_SIZE = 44
    private var neutralTile: Bitmap? = null
    private val colorTileCache = mutableMapOf<Int, BitmapShader>()

    private fun ensureNeutralTile(): Bitmap {
        neutralTile?.let { return it }
        val bmp = Bitmap.createBitmap(TILE_SIZE, TILE_SIZE, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val s = TILE_SIZE.toFloat()

        val darkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color(0x36000000).toArgb()
            style = Paint.Style.STROKE
            strokeWidth = 3.2f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        val lightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color(0x40FFFFFF).toArgb()
            style = Paint.Style.STROKE
            strokeWidth = 2.6f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

        // Draw woven V-stitch rows creating authentic knitted fabric texture
        val cols = 2
        val rows = 2
        val cellW = s / cols
        val cellH = s / rows
        for (r in 0..rows) {
            for (c in 0 until cols) {
                val x0 = c * cellW
                val y0 = (r - 0.5f) * cellH
                val midX = x0 + cellW * 0.5f

                // Left leg of V-stitch shadow & highlight
                val shadowPath = Path().apply {
                    moveTo(x0 + 3f, y0 + 5f)
                    quadTo(x0 + cellW * 0.25f, y0 + cellH * 0.55f, midX - 1f, y0 + cellH - 1f)
                    moveTo(x0 + cellW - 3f, y0 + 5f)
                    quadTo(x0 + cellW * 0.75f, y0 + cellH * 0.55f, midX + 1f, y0 + cellH - 1f)
                }
                canvas.drawPath(shadowPath, darkPaint)

                val hiPath = Path().apply {
                    moveTo(x0 + 5f, y0 + 4f)
                    quadTo(x0 + cellW * 0.28f, y0 + cellH * 0.48f, midX - 1.5f, y0 + cellH - 4f)
                    moveTo(x0 + cellW - 5f, y0 + 4f)
                    quadTo(x0 + cellW * 0.72f, y0 + cellH * 0.48f, midX + 1.5f, y0 + cellH - 4f)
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
