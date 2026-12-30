package com.example.happywool.rendering

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.happywool.model.MatchBurstEvent
import com.example.happywool.model.YarnColor
import com.example.ui.theme.CreamCard
import com.example.ui.theme.HeartRose
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

private enum class MatchParticleKind {
    KNITTED_HEART,
    WOOL_BUTTON_FOUR_HOLE,
    WOOL_BUTTON_TWO_HOLE,
    GOLDEN_STAR,
    SPARKLE_GLINT
}

private data class MatchParticle(
    val kind: MatchParticleKind,
    val startXFrac: Float,
    val startYFrac: Float,
    val driftXFrac: Float,
    val riseYFrac: Float,
    val swayAmpDp: Float,
    val swayFreq: Float,
    val phase: Float,
    val sizeDp: Float,
    val rotationStart: Float,
    val rotationDelta: Float,
    val delayFrac: Float,
    val color: Color,
    val rimColor: Color
)

/**
 * Draws a plush knitted wool heart with subtle V-stitch chevrons, soft shadow, and blanket-stitch rim.
 */
fun DrawScope.drawKnittedHeart(
    center: Offset,
    radius: Float,
    color: Color,
    rimColor: Color = color.copy(alpha = 0.85f),
    stitchColor: Color = CreamCard,
    alpha: Float = 1f
) {
    val a = alpha.coerceIn(0f, 1f)
    if (a <= 0.01f || radius <= 1f) return

    fun buildHeartPath(cx: Float, cy: Float, r: Float): Path = Path().apply {
        moveTo(cx, cy + r * 0.92f)
        cubicTo(
            cx - r * 1.18f, cy + r * 0.28f,
            cx - r * 1.12f, cy - r * 0.88f,
            cx, cy - r * 0.26f
        )
        cubicTo(
            cx + r * 1.12f, cy - r * 0.88f,
            cx + r * 1.18f, cy + r * 0.28f,
            cx, cy + r * 0.92f
        )
        close()
    }

    // Soft underside shadow for tactile loft
    val shadowPath = buildHeartPath(center.x, center.y + radius * 0.14f, radius)
    drawPath(path = shadowPath, color = Color(0xFF2B190B).copy(alpha = 0.20f * a))

    // Main plush wool body
    val heartPath = buildHeartPath(center.x, center.y, radius)
    drawPath(path = heartPath, color = color.copy(alpha = color.alpha * a))

    // Stitched outer outline
    drawPath(
        path = heartPath,
        color = rimColor.copy(alpha = 0.82f * a),
        style = Stroke(width = (radius * 0.14f).coerceAtLeast(1.4f), cap = StrokeCap.Round)
    )

    // Subtle knitted V-stitch chevron weave inside the heart
    val vStroke = (radius * 0.10f).coerceAtLeast(1.1f)
    val weaveColor = stitchColor.copy(alpha = 0.56f * a)
    val rows = listOf(-0.08f to 0.36f, 0.24f to 0.24f, 0.52f to 0.12f)
    rows.forEach { (yOff, halfW) ->
        val cyRow = center.y + radius * yOff
        val vHeight = radius * 0.18f
        val xLeft = center.x - radius * halfW
        val xRight = center.x + radius * halfW
        val step = (radius * 0.26f).coerceAtLeast(2.5f)
        var x = xLeft + step * 0.45f
        while (x <= xRight - step * 0.35f) {
            drawLine(
                color = weaveColor,
                start = Offset(x - step * 0.30f, cyRow - vHeight * 0.45f),
                end = Offset(x, cyRow + vHeight * 0.45f),
                strokeWidth = vStroke,
                cap = StrokeCap.Round
            )
            drawLine(
                color = weaveColor,
                start = Offset(x + step * 0.30f, cyRow - vHeight * 0.45f),
                end = Offset(x, cyRow + vHeight * 0.45f),
                strokeWidth = vStroke,
                cap = StrokeCap.Round
            )
            x += step
        }
    }

    // Soft top-left highlight tuft
    drawCircle(
        color = Color.White.copy(alpha = 0.48f * a),
        radius = radius * 0.16f,
        center = Offset(center.x - radius * 0.38f, center.y - radius * 0.24f)
    )
}

/**
 * Celebratory floating knitted hearts, stitched woolen buttons, golden stars, and sparkle glints
 * triggered on every successful triple match and amplified during combo streaks.
 */
@Composable
fun MatchCelebrationParticlesOverlay(
    matchBurst: MatchBurstEvent?,
    comboStreak: Int,
    comboMultiplier: Int,
    modifier: Modifier = Modifier
) {
    val burstId = matchBurst?.id ?: 0L
    val isCombo = comboStreak >= 2
    val progress = remember { Animatable(1f) }

    val particles = remember(burstId, isCombo, comboMultiplier) {
        if (burstId <= 0L || matchBurst == null) return@remember emptyList()
        val rng = Random(burstId * 131L + comboMultiplier * 37L)
        val matched = matchBurst.color
        val extra = (comboMultiplier - 1).coerceIn(0, 4)

        val heartPalette = listOf(
            HeartRose to Color(0xFFB5414A),
            YarnColor.PINK.baseColor to YarnColor.PINK.shadowColor,
            matched.baseColor to matched.shadowColor,
            Color(0xFFFFB2C1) to Color(0xFFD66A82)
        )
        val buttonPalette = listOf(
            matched.baseColor to matched.shadowColor,
            YarnColor.YELLOW.baseColor to YarnColor.YELLOW.shadowColor,
            YarnColor.TEAL.baseColor to YarnColor.TEAL.shadowColor,
            YarnColor.PINK.baseColor to YarnColor.PINK.shadowColor,
            Color(0xFFF6EFE2) to Color(0xFFBBA88E)
        )

        val list = mutableListOf<MatchParticle>()

        // Floating knitted hearts rising upward around the tapestry
        val heartCount = 5 + extra * 2
        repeat(heartCount) { i ->
            val (fill, rim) = heartPalette[i % heartPalette.size]
            val spread = (i.toFloat() / (heartCount - 1).coerceAtLeast(1)) * 2f - 1f
            list.add(
                MatchParticle(
                    kind = MatchParticleKind.KNITTED_HEART,
                    startXFrac = (0.50f + spread * 0.28f + (rng.nextFloat() - 0.5f) * 0.08f).coerceIn(0.14f, 0.86f),
                    startYFrac = (0.72f + (rng.nextFloat() - 0.5f) * 0.16f).coerceIn(0.55f, 0.90f),
                    driftXFrac = spread * (0.06f + rng.nextFloat() * 0.07f),
                    riseYFrac = 0.52f + rng.nextFloat() * 0.28f + if (isCombo) 0.08f else 0f,
                    swayAmpDp = 10f + rng.nextFloat() * 14f,
                    swayFreq = 2.6f + rng.nextFloat() * 2.2f,
                    phase = rng.nextFloat() * 6.28f,
                    sizeDp = (13f + rng.nextFloat() * 7f) + if (isCombo) 2f else 0f,
                    rotationStart = (rng.nextFloat() - 0.5f) * 26f,
                    rotationDelta = (if (rng.nextBoolean()) 1f else -1f) * (16f + rng.nextFloat() * 24f),
                    delayFrac = (i % 4) * 0.045f,
                    color = fill,
                    rimColor = rim
                )
            )
        }

        // Cozy stitched woolen button sparkles bursting outward
        val buttonCount = 3 + extra
        repeat(buttonCount) { i ->
            val (fill, rim) = buttonPalette[i % buttonPalette.size]
            val angle = (i.toDouble() / buttonCount.toDouble()) * (2.0 * PI) + rng.nextDouble(-0.3, 0.3)
            val rad = 0.28f + rng.nextFloat() * 0.16f
            list.add(
                MatchParticle(
                    kind = if (i % 2 == 0) MatchParticleKind.WOOL_BUTTON_FOUR_HOLE else MatchParticleKind.WOOL_BUTTON_TWO_HOLE,
                    startXFrac = 0.50f + (cos(angle) * 0.10f).toFloat(),
                    startYFrac = 0.54f + (sin(angle) * 0.08f).toFloat(),
                    driftXFrac = (cos(angle) * rad).toFloat(),
                    riseYFrac = -(sin(angle) * rad * 0.72f).toFloat() + 0.22f,
                    swayAmpDp = 5f + rng.nextFloat() * 8f,
                    swayFreq = 2.2f + rng.nextFloat() * 1.5f,
                    phase = rng.nextFloat() * 6.28f,
                    sizeDp = 12f + rng.nextFloat() * 6f,
                    rotationStart = rng.nextFloat() * 60f - 30f,
                    rotationDelta = (if (rng.nextBoolean()) 1f else -1f) * (90f + rng.nextFloat() * 90f),
                    delayFrac = (i % 3) * 0.03f,
                    color = fill,
                    rimColor = rim
                )
            )
        }

        // Twinkling golden stars & crisp cross-sparkle glints
        val sparkleCount = 8 + extra * 3
        repeat(sparkleCount) { i ->
            val angle = (i.toDouble() / sparkleCount.toDouble()) * (2.0 * PI) + (burstId % 5) * 0.22
            val rad = 0.24f + rng.nextFloat() * 0.24f
            val isStar = (i % 2 == 0) && (isCombo || i % 4 == 0)
            list.add(
                MatchParticle(
                    kind = if (isStar) MatchParticleKind.GOLDEN_STAR else MatchParticleKind.SPARKLE_GLINT,
                    startXFrac = 0.50f + (cos(angle) * 0.08f).toFloat(),
                    startYFrac = 0.52f + (sin(angle) * 0.06f).toFloat(),
                    driftXFrac = (cos(angle) * rad).toFloat(),
                    riseYFrac = -(sin(angle) * rad * 0.85f).toFloat() + 0.14f,
                    swayAmpDp = 3f + rng.nextFloat() * 5f,
                    swayFreq = 4.0f + rng.nextFloat() * 2.0f,
                    phase = rng.nextFloat() * 6.28f,
                    sizeDp = if (isStar) 8f + rng.nextFloat() * 6f else 6f + rng.nextFloat() * 5f,
                    rotationStart = rng.nextFloat() * 45f,
                    rotationDelta = (if (rng.nextBoolean()) 1f else -1f) * (50f + rng.nextFloat() * 60f),
                    delayFrac = (i % 5) * 0.025f,
                    color = if (i % 3 == 0) CreamCard else Color(0xFFFFE57F),
                    rimColor = Color(0xFFD6A832)
                )
            )
        }
        list
    }

    LaunchedEffect(burstId) {
        if (burstId > 0L) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = if (isCombo) 1320 else 1120,
                    easing = LinearEasing
                )
            )
        }
    }

    if (burstId <= 0L || particles.isEmpty() || progress.value >= 1f) return

    val globalT = progress.value
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        particles.forEach { p ->
            val span = (1f - p.delayFrac).coerceAtLeast(0.4f)
            val localT = ((globalT - p.delayFrac) / span).coerceIn(0f, 1f)
            if (localT <= 0f || localT >= 1f) return@forEach

            // Smooth decelerated float curve
            val easeOut = 1f - (1f - localT).pow(2.4f)
            // Elastic pop-in scale, holding steady, tapering delicately at the end
            val scale = when {
                localT < 0.16f -> {
                    val s = localT / 0.16f
                    0.25f + s * 0.92f // slight plush bounce to 1.17x
                }
                localT < 0.28f -> {
                    val s = (localT - 0.16f) / 0.12f
                    1.17f - s * 0.17f
                }
                localT > 0.72f -> {
                    val s = (localT - 0.72f) / 0.28f
                    1f - s * 0.35f
                }
                else -> 1f
            }
            val alpha = when {
                localT < 0.08f -> localT / 0.08f
                localT > 0.62f -> 1f - ((localT - 0.62f) / 0.38f).pow(1.4f)
                else -> 1f
            }.coerceIn(0f, 1f)

            val swayX = sin(localT * p.swayFreq * PI.toFloat() + p.phase) * p.swayAmpDp * density
            val x = (p.startXFrac + p.driftXFrac * easeOut) * w + swayX
            val y = (p.startYFrac - p.riseYFrac * easeOut) * h
            val angle = p.rotationStart + p.rotationDelta * easeOut
            val radius = p.sizeDp * density * scale

            when (p.kind) {
                MatchParticleKind.KNITTED_HEART -> {
                    rotate(angle, pivot = Offset(x, y)) {
                        drawKnittedHeart(
                            center = Offset(x, y),
                            radius = radius * 0.62f,
                            color = p.color,
                            rimColor = p.rimColor,
                            alpha = alpha
                        )
                    }
                }
                MatchParticleKind.WOOL_BUTTON_FOUR_HOLE -> {
                    // Subtle sparkle halo behind the button
                    val twinkle = 0.55f + 0.45f * cos(localT * 10f + p.phase)
                    val glintLen = radius * 0.85f * twinkle
                    drawLine(
                        color = Color(0xFFFFE57F).copy(alpha = alpha * 0.85f),
                        start = Offset(x - glintLen, y),
                        end = Offset(x + glintLen, y),
                        strokeWidth = 2.0f * density,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color(0xFFFFE57F).copy(alpha = alpha * 0.85f),
                        start = Offset(x, y - glintLen),
                        end = Offset(x, y + glintLen),
                        strokeWidth = 2.0f * density,
                        cap = StrokeCap.Round
                    )
                    rotate(angle, pivot = Offset(x, y)) {
                        drawWoolenButton(
                            center = Offset(x, y),
                            radius = radius * 0.56f,
                            color = p.color,
                            rimColor = p.rimColor,
                            fourHoles = true,
                            alpha = alpha
                        )
                    }
                }
                MatchParticleKind.WOOL_BUTTON_TWO_HOLE -> {
                    val twinkle = 0.5f + 0.5f * sin(localT * 9f + p.phase)
                    val glintLen = radius * 0.78f * twinkle
                    drawLine(
                        color = CreamCard.copy(alpha = alpha * 0.85f),
                        start = Offset(x - glintLen, y),
                        end = Offset(x + glintLen, y),
                        strokeWidth = 1.8f * density,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = CreamCard.copy(alpha = alpha * 0.85f),
                        start = Offset(x, y - glintLen),
                        end = Offset(x, y + glintLen),
                        strokeWidth = 1.8f * density,
                        cap = StrokeCap.Round
                    )
                    rotate(angle, pivot = Offset(x, y)) {
                        drawWoolenButton(
                            center = Offset(x, y),
                            radius = radius * 0.52f,
                            color = p.color,
                            rimColor = p.rimColor,
                            fourHoles = false,
                            alpha = alpha
                        )
                    }
                }
                MatchParticleKind.GOLDEN_STAR -> {
                    val pulse = 0.78f + 0.22f * cos(localT * 10f + p.phase)
                    rotate(angle, pivot = Offset(x, y)) {
                        drawStarParticle(
                            center = Offset(x, y),
                            outerRadius = radius * 0.72f * pulse,
                            color = p.color.copy(alpha = alpha),
                            outlineColor = p.rimColor.copy(alpha = alpha * 0.75f)
                        )
                    }
                }
                MatchParticleKind.SPARKLE_GLINT -> {
                    val pulse = 0.55f + 0.45f * cos(localT * 12f + p.phase)
                    val len = radius * 0.72f * pulse
                    drawLine(
                        color = p.color.copy(alpha = alpha),
                        start = Offset(x - len, y),
                        end = Offset(x + len, y),
                        strokeWidth = 2.4f * density,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = p.color.copy(alpha = alpha),
                        start = Offset(x, y - len),
                        end = Offset(x, y + len),
                        strokeWidth = 2.4f * density,
                        cap = StrokeCap.Round
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = alpha * 0.9f),
                        radius = (len * 0.24f).coerceAtLeast(1.2f),
                        center = Offset(x, y)
                    )
                }
            }
        }
    }
}
