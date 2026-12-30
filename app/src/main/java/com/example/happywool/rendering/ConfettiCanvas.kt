package com.example.happywool.rendering

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.happywool.model.YarnColor
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiPiece(
    val xFraction: Float,
    val startY: Float,
    val speedY: Float,
    val driftAmp: Float,
    val driftFreq: Float,
    val phase: Float,
    val sizeDp: Float,
    val rotationSpeed: Float,
    val color: Color,
    val rimColor: Color,
    val shape: Int, // 0 = ribbon, 1 = 4-hole wool button, 2 = sparkle, 3 = 5-point star, 4 = 2-hole craft button
    val floatsUp: Boolean
)

@Composable
fun ConfettiOverlay(
    modifier: Modifier = Modifier,
    particleCount: Int = 54
) {
    val palette = remember {
        listOf(
            YarnColor.YELLOW.baseColor to YarnColor.YELLOW.shadowColor,
            YarnColor.PINK.baseColor to YarnColor.PINK.shadowColor,
            YarnColor.BLUE.baseColor to YarnColor.BLUE.shadowColor,
            YarnColor.GREEN.baseColor to YarnColor.GREEN.shadowColor,
            YarnColor.PURPLE.baseColor to YarnColor.PURPLE.shadowColor,
            YarnColor.ORANGE.baseColor to YarnColor.ORANGE.shadowColor,
            Color(0xFFFFE57F) to Color(0xFFD6A832),
            Color(0xFFF6EFE2) to Color(0xFFBBA88E)
        )
    }

    val pieces = remember(particleCount) {
        val rng = Random(42)
        List(particleCount) { idx ->
            val (base, rim) = palette[idx % palette.size]
            val shape = when {
                idx % 5 == 0 -> 1 // 4-hole woolen button
                idx % 5 == 1 -> 3 // 5-point star
                idx % 5 == 2 -> 0 // ribbon
                idx % 5 == 3 -> 4 // 2-hole floating button
                else -> 2         // twinkle sparkle
            }
            val floatsUp = (shape == 1 || shape == 4) && idx % 2 == 0
            ConfettiPiece(
                xFraction = rng.nextFloat(),
                startY = if (floatsUp) 0.85f + rng.nextFloat() * 0.45f else -0.15f - rng.nextFloat() * 0.70f,
                speedY = when (shape) {
                    1, 4 -> 0.14f + rng.nextFloat() * 0.14f
                    3 -> 0.18f + rng.nextFloat() * 0.18f
                    else -> 0.24f + rng.nextFloat() * 0.26f
                },
                driftAmp = 14f + rng.nextFloat() * 26f,
                driftFreq = 1.4f + rng.nextFloat() * 2.0f,
                phase = rng.nextFloat() * 6.28f,
                sizeDp = when (shape) {
                    1, 4 -> 13f + rng.nextFloat() * 8f
                    3 -> 10f + rng.nextFloat() * 9f
                    else -> 7f + rng.nextFloat() * 7f
                },
                rotationSpeed = (if (rng.nextBoolean()) 1f else -1f) * (35f + rng.nextFloat() * 110f),
                color = base,
                rimColor = rim,
                shape = shape,
                floatsUp = floatsUp
            )
        }
    }

    var elapsedNanos by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        val start = withFrameNanos { it }
        while (true) {
            withFrameNanos { now ->
                elapsedNanos = now - start
            }
        }
    }

    val seconds = elapsedNanos / 1_000_000_000f

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val span = 1.32f

        pieces.forEach { p ->
            val raw = if (p.floatsUp) {
                p.startY - seconds * p.speedY
            } else {
                p.startY + seconds * p.speedY
            }
            val yNorm = (((raw % span) + span) % span) - 0.16f
            val y = yNorm * h
            val x = p.xFraction * w + sin(seconds * p.driftFreq + p.phase) * p.driftAmp
            val angle = seconds * p.rotationSpeed
            val s = p.sizeDp * density

            when (p.shape) {
                0 -> rotate(angle, pivot = Offset(x, y)) {
                    drawRect(
                        color = p.color,
                        topLeft = Offset(x - s * 0.6f, y - s * 0.28f),
                        size = Size(s * 1.2f, s * 0.56f)
                    )
                }
                1 -> rotate(angle * 0.55f, pivot = Offset(x, y)) {
                    drawWoolenButton(center = Offset(x, y), radius = s * 0.55f, color = p.color, rimColor = p.rimColor, fourHoles = true)
                }
                3 -> {
                    val pulse = 0.78f + 0.22f * cos(seconds * 4.2f + p.phase)
                    rotate(angle * 0.65f, pivot = Offset(x, y)) {
                        drawStarParticle(center = Offset(x, y), outerRadius = s * 0.62f * pulse, color = p.color, outlineColor = p.rimColor.copy(alpha = 0.55f))
                    }
                }
                4 -> rotate(angle * 0.45f, pivot = Offset(x, y)) {
                    drawWoolenButton(center = Offset(x, y), radius = s * 0.50f, color = p.color, rimColor = p.rimColor, fourHoles = false)
                }
                else -> {
                    val pulse = 0.62f + 0.38f * cos(seconds * 5.2f + p.phase)
                    val len = s * 0.60f * pulse
                    drawLine(p.color, Offset(x - len, y), Offset(x + len, y), strokeWidth = 3f, cap = StrokeCap.Round)
                    drawLine(p.color, Offset(x, y - len), Offset(x, y + len), strokeWidth = 3f, cap = StrokeCap.Round)
                    drawCircle(Color.White.copy(alpha = 0.85f), radius = len * 0.22f, center = Offset(x, y))
                }
            }
        }
    }
}

/**
 * Draws a charming stitched woolen craft button with bevel rim, soft sheen, and crossed yarn thread.
 */
fun DrawScope.drawWoolenButton(
    center: Offset,
    radius: Float,
    color: Color,
    rimColor: Color,
    fourHoles: Boolean = true,
    alpha: Float = 1f
) {
    val a = alpha.coerceIn(0f, 1f)
    if (a <= 0.01f) return
    // Soft underside shadow
    drawCircle(
        color = Color(0x332B190B).copy(alpha = 0.20f * a),
        radius = radius,
        center = Offset(center.x, center.y + radius * 0.14f)
    )
    // Main button body
    drawCircle(color = color.copy(alpha = color.alpha * a), radius = radius, center = center)
    // Raised rim border
    drawCircle(
        color = rimColor.copy(alpha = 0.82f * a),
        radius = radius * 0.90f,
        center = center,
        style = Stroke(width = (radius * 0.18f).coerceAtLeast(1.8f))
    )
    // Soft inner stitched groove
    drawCircle(
        color = Color.White.copy(alpha = 0.35f * a),
        radius = radius * 0.72f,
        center = Offset(center.x - radius * 0.04f, center.y - radius * 0.06f),
        style = Stroke(width = (radius * 0.08f).coerceAtLeast(1f))
    )

    val holeR = (radius * 0.13f).coerceAtLeast(1.4f)
    val holeColor = Color(0xAA3B281B).copy(alpha = 0.67f * a)
    val stitchColor = Color(0xFFFDF8EE).copy(alpha = a)
    val stitchW = (radius * 0.11f).coerceAtLeast(1.3f)

    if (fourHoles) {
        val off = radius * 0.26f
        val tl = Offset(center.x - off, center.y - off)
        val tr = Offset(center.x + off, center.y - off)
        val bl = Offset(center.x - off, center.y + off)
        val br = Offset(center.x + off, center.y + off)
        listOf(tl, tr, bl, br).forEach { drawCircle(holeColor, holeR, it) }
        drawLine(stitchColor, tl, br, strokeWidth = stitchW, cap = StrokeCap.Round)
        drawLine(stitchColor, tr, bl, strokeWidth = stitchW, cap = StrokeCap.Round)
    } else {
        val off = radius * 0.26f
        val left = Offset(center.x - off, center.y)
        val right = Offset(center.x + off, center.y)
        drawCircle(holeColor, holeR, left)
        drawCircle(holeColor, holeR, right)
        drawLine(stitchColor, left, right, strokeWidth = stitchW, cap = StrokeCap.Round)
    }
}

/**
 * Draws a crisp 5-point star particle with soft highlight stroke.
 */
fun DrawScope.drawStarParticle(
    center: Offset,
    outerRadius: Float,
    color: Color,
    outlineColor: Color = Color.White.copy(alpha = 0.5f)
) {
    val innerRadius = outerRadius * 0.44f
    val path = Path()
    for (i in 0 until 10) {
        val angleRad = (-90.0 + i * 36.0) * PI / 180.0
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val px = center.x + (cos(angleRad) * r).toFloat()
        val py = center.y + (sin(angleRad) * r).toFloat()
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
    drawPath(path = path, color = color)
    drawPath(path = path, color = outlineColor, style = Stroke(width = (outerRadius * 0.12f).coerceAtLeast(1f)))
}
