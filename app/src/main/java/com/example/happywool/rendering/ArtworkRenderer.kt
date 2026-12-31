package com.example.happywool.rendering

import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import com.example.happywool.model.ArtworkRegionState
import com.example.happywool.model.LevelData
import com.example.happywool.model.PathCommand
import com.example.happywool.model.RegionPathDefinition
import com.example.happywool.model.YarnColor
import com.example.ui.theme.CreamFabricNeutral
import com.example.ui.theme.InkCharcoal

fun buildAndroidPath(def: RegionPathDefinition, width: Float, height: Float): Path {
    val path = Path()
    appendShapeToPath(path, def, width, height)
    return path
}

private fun appendShapeToPath(path: Path, def: RegionPathDefinition, w: Float, h: Float) {
    val minDim = minOf(w, h)
    when (def) {
        is RegionPathDefinition.Circle -> {
            path.addCircle(def.cx * w, def.cy * h, def.radius * minDim, Path.Direction.CW)
        }
        is RegionPathDefinition.Oval -> {
            path.addOval(
                RectF(def.left * w, def.top * h, def.right * w, def.bottom * h),
                Path.Direction.CW
            )
        }
        is RegionPathDefinition.Polygon -> {
            if (def.points.isNotEmpty()) {
                path.moveTo(def.points[0].x * w, def.points[0].y * h)
                for (i in 1 until def.points.size) {
                    path.lineTo(def.points[i].x * w, def.points[i].y * h)
                }
                path.close()
            }
        }
        is RegionPathDefinition.CustomPath -> {
            def.commands.forEach { cmd ->
                when (cmd) {
                    is PathCommand.MoveTo -> path.moveTo(cmd.x * w, cmd.y * h)
                    is PathCommand.LineTo -> path.lineTo(cmd.x * w, cmd.y * h)
                    is PathCommand.QuadTo -> path.quadTo(cmd.cx * w, cmd.cy * h, cmd.x * w, cmd.y * h)
                    is PathCommand.CubicTo -> path.cubicTo(
                        cmd.cx1 * w, cmd.cy1 * h,
                        cmd.cx2 * w, cmd.cy2 * h,
                        cmd.x * w, cmd.y * h
                    )
                    is PathCommand.Close -> path.close()
                }
            }
        }
        is RegionPathDefinition.MultiShape -> {
            def.shapes.forEach { sub ->
                appendShapeToPath(path, sub, w, h)
            }
        }
    }
}

@Composable
fun KnittedArtworkCanvas(
    level: LevelData,
    regionStates: List<ArtworkRegionState>,
    modifier: Modifier = Modifier,
    highlightNextRegion: Boolean = true,
    showCompleteGlow: Boolean = false,
    mutedPreview: Boolean = false
) {
    val completedCount = remember(regionStates) { regionStates.count { it.completed } }
    val fillReveal by animateFloatAsState(
        targetValue = completedCount.toFloat(),
        animationSpec = tween(durationMillis = 520),
        label = "region_fill_reveal"
    )
    val stateById = remember(regionStates) { regionStates.associateBy { it.regionId } }
    val nextRegionId = remember(regionStates) { regionStates.firstOrNull { !it.completed }?.regionId }

    val orderedRegions = remember(level) {
        level.regions.sortedBy { if (it.isBackground) 0 else 1 }
    }

    val canvasAnim = rememberInfiniteTransition(label = "knitted_canvas_anim")
    val guideDashPhase by canvasAnim.animateFloat(
        initialValue = 0f,
        targetValue = 40f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "guide_dash_phase"
    )
    val guidePulseAlpha by canvasAnim.animateFloat(
        initialValue = 0.58f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 950),
            repeatMode = RepeatMode.Reverse
        ),
        label = "guide_pulse_alpha"
    )
    val shimmerX by canvasAnim.animateFloat(
        initialValue = -0.4f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "complete_shimmer"
    )

    val outlinePaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color(0xFF5A4C43).toArgb()
            style = Paint.Style.STROKE
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
        }
    }
    val dashedGuidePaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color(0xAA736459).toArgb()
            style = Paint.Style.STROKE
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
            pathEffect = DashPathEffect(floatArrayOf(12f, 8f), 0f)
        }
    }
    val highlightGuidePaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color(0xFFD69F34).toArgb()
            style = Paint.Style.STROKE
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
            pathEffect = DashPathEffect(floatArrayOf(12f, 8f), 0f)
        }
    }
    val highlightGlowPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color(0x55FFD54F).toArgb()
            style = Paint.Style.STROKE
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
        }
    }
    val knitPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
        }
    }
    val mutedGuideFill = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color(0x16B5A897).toArgb()
            style = Paint.Style.FILL
        }
    }
    val innerShadePaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color(0x36000000).toArgb()
            style = Paint.Style.STROKE
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
        }
    }

    val orderIndexById = remember(level) {
        level.regions.mapIndexed { idx, r -> r.id to idx }.toMap()
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 1f || h <= 1f) return@Canvas

        val strokeWidth = (minOf(w, h) * 0.016f).coerceIn(2f, 5.5f)
        outlinePaint.strokeWidth = strokeWidth
        dashedGuidePaint.strokeWidth = (strokeWidth * 0.9f).coerceAtLeast(1.8f)
        highlightGuidePaint.strokeWidth = (strokeWidth * 1.2f).coerceAtLeast(2.4f)
        highlightGuidePaint.pathEffect = DashPathEffect(floatArrayOf(12f, 8f), -guideDashPhase)
        highlightGuidePaint.alpha = (guidePulseAlpha * 255).toInt().coerceIn(130, 255)
        highlightGlowPaint.strokeWidth = (strokeWidth * 3.1f).coerceAtLeast(5.5f)
        highlightGlowPaint.alpha = (guidePulseAlpha * 95).toInt().coerceIn(30, 110)
        innerShadePaint.strokeWidth = strokeWidth * 2f

        val baseClothColor = if (mutedPreview) Color(0xFFDAD1C3) else CreamFabricNeutral

        drawIntoCanvas { canvas ->
            val native = canvas.nativeCanvas
            knitPaint.shader = KnitTextureRenderer.shaderForColor(baseClothColor)
            native.drawRect(0f, 0f, w, h, knitPaint)

            // Draw regions with knitted texture
            orderedRegions.forEach { region ->
                val path = buildAndroidPath(region.pathDefinition, w, h)
                val state = stateById[region.id]
                val assignedColor = state?.assignedColor
                val isCompleted = state?.completed == true && !mutedPreview

                native.save()
                native.clipPath(path)

                if (isCompleted && assignedColor != null) {
                    val idx = orderIndexById[region.id] ?: 0
                    val localProgress = (fillReveal - idx).coerceIn(0f, 1f)
                    if (localProgress < 1f) {
                        knitPaint.shader = KnitTextureRenderer.shaderForColor(baseClothColor)
                        native.drawRect(0f, 0f, w, h, knitPaint)

                        val target = region.pathDefinition.targetPoint
                        val maxRadius = kotlin.math.hypot(w.toDouble(), h.toDouble()).toFloat()
                        knitPaint.shader = KnitTextureRenderer.shaderForColor(assignedColor.baseColor)
                        native.drawCircle(target.x * w, target.y * h, maxRadius * localProgress, knitPaint)
                    } else {
                        knitPaint.shader = KnitTextureRenderer.shaderForColor(assignedColor.baseColor)
                        native.drawRect(0f, 0f, w, h, knitPaint)
                    }
                    native.drawPath(path, innerShadePaint)
                } else {
                    knitPaint.shader = KnitTextureRenderer.shaderForColor(baseClothColor)
                    native.drawRect(0f, 0f, w, h, knitPaint)
                    if (!region.isBackground) {
                        native.drawPath(path, mutedGuideFill)
                    }
                }
                native.restore()
            }

            // Tactile woven Aida cloth cross-grid lines and subtle stitch intersections
            val gridStep = (minOf(w, h) / 14f).coerceAtLeast(12f)
            val tick = (gridStep * 0.14f).coerceAtLeast(2f)
            var gx = gridStep
            while (gx < w) {
                drawLine(Color(0x146B533E), Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f)
                gx += gridStep
            }
            var gy = gridStep
            while (gy < h) {
                drawLine(Color(0x146B533E), Offset(0f, gy), Offset(w, gy), strokeWidth = 1f)
                gy += gridStep
            }
            if (!mutedPreview) {
                var cx = gridStep
                while (cx < w) {
                    var cy = gridStep
                    while (cy < h) {
                        drawLine(
                            color = Color(0x1E6B533E),
                            start = Offset(cx - tick, cy),
                            end = Offset(cx + tick, cy),
                            strokeWidth = 1.1f,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = Color(0x1E6B533E),
                            start = Offset(cx, cy - tick),
                            end = Offset(cx, cy + tick),
                            strokeWidth = 1.1f,
                            cap = StrokeCap.Round
                        )
                        cy += gridStep
                    }
                    cx += gridStep
                }
            }

            // Crisp animated golden stitch highlight for next region, dashed guides for remaining, solid ink when filled
            orderedRegions.forEach { region ->
                if (!region.isBackground) {
                    val path = buildAndroidPath(region.pathDefinition, w, h)
                    val state = stateById[region.id]
                    val filled = state?.completed == true && !mutedPreview
                    if (filled) {
                        native.drawPath(path, outlinePaint)
                    } else if (highlightNextRegion && region.id == nextRegionId && !mutedPreview) {
                        native.drawPath(path, highlightGlowPaint)
                        native.drawPath(path, highlightGuidePaint)
                    } else {
                        native.drawPath(path, dashedGuidePaint)
                    }
                }
            }
        }

        if (!mutedPreview) {
            drawPatternDetails(level.id, w, h, strokeWidth)
            // Subtle woven corner tack stitches anchoring the tapestry canvas
            val pad = (minOf(w, h) * 0.045f).coerceAtLeast(8f)
            val tack = (minOf(w, h) * 0.025f).coerceAtLeast(5f)
            val tackColor = Color(0x558B6F4E)
            listOf(
                Offset(pad, pad) to Offset(pad + tack, pad + tack),
                Offset(w - pad, pad) to Offset(w - pad - tack, pad + tack),
                Offset(pad, h - pad) to Offset(pad + tack, h - pad - tack),
                Offset(w - pad, h - pad) to Offset(w - pad - tack, h - pad - tack)
            ).forEach { (start, end) ->
                drawLine(tackColor, start, end, strokeWidth = 2f, cap = StrokeCap.Round)
            }
        }
        if (showCompleteGlow) {
            drawRect(color = Color(0x16FFE98A))
            val bandW = w * 0.30f
            val leftX = shimmerX * w - bandW * 0.5f
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0x45FFF8D1),
                        Color.Transparent
                    ),
                    start = Offset(leftX, 0f),
                    end = Offset(leftX + bandW, h * 0.55f)
                )
            )
        }
    }
}

@Composable
fun SavedArtworkMiniCanvas(
    level: LevelData,
    regionColors: Map<Int, YarnColor>,
    modifier: Modifier = Modifier,
    mutedPreview: Boolean = false
) {
    val syntheticStates = remember(level, regionColors) {
        level.regions.map { r ->
            ArtworkRegionState(
                regionId = r.id,
                name = r.name,
                progressWeight = r.progressWeight,
                assignedColor = regionColors[r.id],
                animationProgress = 1f,
                completed = regionColors[r.id] != null,
                isBackground = r.isBackground
            )
        }
    }
    KnittedArtworkCanvas(
        level = level,
        regionStates = syntheticStates,
        modifier = modifier,
        highlightNextRegion = false,
        showCompleteGlow = false,
        mutedPreview = mutedPreview
    )
}

private fun DrawScope.drawPatternDetails(levelId: Int, w: Float, h: Float, sw: Float) {
    val ink = InkCharcoal.copy(alpha = 0.72f)
    val stroke = Stroke(width = (sw * 0.65f).coerceAtLeast(1.8f), cap = StrokeCap.Round, join = StrokeJoin.Round)
    when (levelId) {
        1 -> {
            // Adorable knitted Kitten & Flower stitched outlines matching the cozy reference photo
            val outline = Stroke(width = (sw * 0.95f).coerceAtLeast(2.6f), cap = StrokeCap.Round, join = StrokeJoin.Round)
            val detail = Stroke(width = (sw * 0.70f).coerceAtLeast(2.0f), cap = StrokeCap.Round, join = StrokeJoin.Round)

            // Right ear + inner ear
            val rightEar = androidx.compose.ui.graphics.Path().apply {
                moveTo(0.55f * w, 0.27f * h)
                cubicTo(0.62f * w, 0.17f * h, 0.72f * w, 0.12f * h, 0.75f * w, 0.17f * h)
                cubicTo(0.77f * w, 0.23f * h, 0.73f * w, 0.34f * h, 0.69f * w, 0.38f * h)
            }
            drawPath(rightEar, ink, style = outline)
            val innerRightEar = androidx.compose.ui.graphics.Path().apply {
                moveTo(0.60f * w, 0.28f * h)
                cubicTo(0.64f * w, 0.21f * h, 0.70f * w, 0.18f * h, 0.71f * w, 0.22f * h)
                cubicTo(0.71f * w, 0.27f * h, 0.68f * w, 0.32f * h, 0.66f * w, 0.34f * h)
            }
            drawPath(innerRightEar, ink.copy(alpha = 0.55f), style = detail)

            // Head crown & right cheek curve
            val headCurve = androidx.compose.ui.graphics.Path().apply {
                moveTo(0.39f * w, 0.27f * h)
                cubicTo(0.45f * w, 0.23f * h, 0.53f * w, 0.23f * h, 0.59f * w, 0.27f * h)
            }
            drawPath(headCurve, ink, style = outline)
            val rightCheek = androidx.compose.ui.graphics.Path().apply {
                moveTo(0.69f * w, 0.38f * h)
                cubicTo(0.73f * w, 0.44f * h, 0.72f * w, 0.52f * h, 0.63f * w, 0.58f * h)
                cubicTo(0.56f * w, 0.63f * h, 0.48f * w, 0.64f * h, 0.41f * w, 0.62f * h)
            }
            drawPath(rightCheek, ink, style = outline)

            // Seated kitten body, little front paw, and back curve
            val bodyLeft = androidx.compose.ui.graphics.Path().apply {
                moveTo(0.28f * w, 0.61f * h)
                cubicTo(0.22f * w, 0.71f * h, 0.22f * w, 0.86f * h, 0.26f * w, 0.94f * h)
            }
            drawPath(bodyLeft, ink, style = outline)
            val bodyRight = androidx.compose.ui.graphics.Path().apply {
                moveTo(0.59f * w, 0.60f * h)
                cubicTo(0.63f * w, 0.70f * h, 0.63f * w, 0.84f * h, 0.59f * w, 0.94f * h)
            }
            drawPath(bodyRight, ink, style = outline)
            val frontPaw = androidx.compose.ui.graphics.Path().apply {
                moveTo(0.40f * w, 0.93f * h)
                cubicTo(0.39f * w, 0.78f * h, 0.48f * w, 0.76f * h, 0.50f * w, 0.93f * h)
            }
            drawPath(frontPaw, ink, style = detail)
            // Soft tummy & back line
            val tummy = androidx.compose.ui.graphics.Path().apply {
                moveTo(0.31f * w, 0.64f * h)
                cubicTo(0.33f * w, 0.74f * h, 0.38f * w, 0.84f * h, 0.40f * w, 0.93f * h)
            }
            drawPath(tummy, ink.copy(alpha = 0.65f), style = detail)

            // Forehead kitten stripes
            drawLine(ink.copy(alpha = 0.70f), Offset(0.46f * w, 0.25f * h), Offset(0.44f * w, 0.34f * h), detail.width, StrokeCap.Round)
            drawLine(ink.copy(alpha = 0.70f), Offset(0.52f * w, 0.25f * h), Offset(0.51f * w, 0.33f * h), detail.width, StrokeCap.Round)

            // Cute big sparkling eyes
            val eyeR = minOf(w, h) * 0.056f
            val leftEye = Offset(0.42f * w, 0.45f * h)
            val rightEye = Offset(0.61f * w, 0.42f * h)
            drawCircle(ink.copy(alpha = 0.86f), eyeR, leftEye)
            drawCircle(Color(0xFFFAF5EA), eyeR * 0.40f, Offset(leftEye.x - eyeR * 0.28f, leftEye.y - eyeR * 0.28f))
            drawCircle(Color(0xFFFAF5EA), eyeR * 0.18f, Offset(leftEye.x + eyeR * 0.30f, leftEye.y + eyeR * 0.24f))

            drawCircle(ink.copy(alpha = 0.86f), eyeR * 0.95f, rightEye)
            drawCircle(Color(0xFFFAF5EA), eyeR * 0.38f, Offset(rightEye.x - eyeR * 0.26f, rightEye.y - eyeR * 0.28f))
            drawCircle(Color(0xFFFAF5EA), eyeR * 0.17f, Offset(rightEye.x + eyeR * 0.28f, rightEye.y + eyeR * 0.24f))

            // Happy little eyebrows
            drawLine(ink.copy(alpha = 0.75f), Offset(0.36f * w, 0.36f * h), Offset(0.42f * w, 0.34f * h), detail.width, StrokeCap.Round)
            drawLine(ink.copy(alpha = 0.75f), Offset(0.56f * w, 0.32f * h), Offset(0.62f * w, 0.32f * h), detail.width, StrokeCap.Round)

            // Cute nose & happy smiling mouth
            drawCircle(ink, sw * 0.65f, Offset(0.54f * w, 0.49f * h))
            val smile = androidx.compose.ui.graphics.Path().apply {
                moveTo(0.49f * w, 0.54f * h)
                cubicTo(0.52f * w, 0.60f * h, 0.59f * w, 0.59f * h, 0.60f * w, 0.52f * h)
            }
            drawPath(smile, ink, style = detail)

            // Delicate curved whiskers on the right cheek
            drawLine(ink.copy(alpha = 0.80f), Offset(0.67f * w, 0.43f * h), Offset(0.79f * w, 0.40f * h), detail.width * 0.85f, StrokeCap.Round)
            drawLine(ink.copy(alpha = 0.80f), Offset(0.69f * w, 0.47f * h), Offset(0.80f * w, 0.46f * h), detail.width * 0.85f, StrokeCap.Round)
        }
        3 -> {
            drawLine(ink.copy(alpha = 0.5f), Offset(0.40f * w, 0.56f * h), Offset(0.56f * w, 0.74f * h), stroke.width * 0.7f, StrokeCap.Round)
            drawLine(ink.copy(alpha = 0.5f), Offset(0.60f * w, 0.56f * h), Offset(0.44f * w, 0.74f * h), stroke.width * 0.7f, StrokeCap.Round)
        }
        6 -> {
            drawLine(ink, Offset(0.16f * w, 0.57f * h), Offset(0.31f * w, 0.59f * h), stroke.width * 0.8f, StrokeCap.Round)
            drawLine(ink, Offset(0.17f * w, 0.65f * h), Offset(0.31f * w, 0.63f * h), stroke.width * 0.8f, StrokeCap.Round)
            drawLine(ink, Offset(0.84f * w, 0.57f * h), Offset(0.69f * w, 0.59f * h), stroke.width * 0.8f, StrokeCap.Round)
            drawLine(ink, Offset(0.83f * w, 0.65f * h), Offset(0.69f * w, 0.63f * h), stroke.width * 0.8f, StrokeCap.Round)
            drawLine(ink, Offset(0.50f * w, 0.65f * h), Offset(0.46f * w, 0.70f * h), stroke.width * 0.85f, StrokeCap.Round)
            drawLine(ink, Offset(0.50f * w, 0.65f * h), Offset(0.54f * w, 0.70f * h), stroke.width * 0.85f, StrokeCap.Round)
        }
        7 -> {
            drawLine(ink, Offset(0.30f * w, 0.54f * h), Offset(0.30f * w, 0.66f * h), stroke.width * 0.7f)
            drawLine(ink, Offset(0.25f * w, 0.60f * h), Offset(0.35f * w, 0.60f * h), stroke.width * 0.7f)
            drawCircle(ink, sw * 0.5f, Offset(0.47f * w, 0.74f * h))
        }
        9 -> {
            drawCircle(ink, sw * 0.7f, Offset(0.41f * w, 0.36f * h))
            drawCircle(ink, sw * 0.7f, Offset(0.59f * w, 0.36f * h))
            drawCircle(ink, sw * 0.8f, Offset(0.50f * w, 0.43f * h))
            drawLine(ink, Offset(0.50f * w, 0.44f * h), Offset(0.50f * w, 0.48f * h), stroke.width * 0.8f, StrokeCap.Round)
        }
        10 -> {
            drawCircle(Color(0xFFFCF8F0), sw * 1.45f, Offset(0.50f * w, 0.50f * h))
            drawCircle(ink, sw * 1.45f, Offset(0.50f * w, 0.50f * h), style = stroke)
            drawCircle(ink, sw * 0.35f, Offset(0.48f * w, 0.50f * h))
            drawCircle(ink, sw * 0.35f, Offset(0.52f * w, 0.50f * h))
        }
    }
}
