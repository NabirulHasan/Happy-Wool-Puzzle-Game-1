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
            color = Color(0xFF4F4640).toArgb()
            style = Paint.Style.STROKE
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
        }
    }
    val dashedGuidePaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color(0x997B7268).toArgb()
            style = Paint.Style.STROKE
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
            pathEffect = DashPathEffect(floatArrayOf(12f, 9f), 0f)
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
            color = Color(0x18B5A897).toArgb()
            style = Paint.Style.FILL
        }
    }
    val innerShadePaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color(0x22000000).toArgb()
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
            drawLine(ink, Offset(0.54f * w, 0.28f * h), Offset(0.68f * w, 0.17f * h), stroke.width, StrokeCap.Round)
            drawCircle(ink.copy(alpha = 0.24f), sw * 0.45f, Offset(0.42f * w, 0.56f * h))
            drawCircle(ink.copy(alpha = 0.24f), sw * 0.45f, Offset(0.56f * w, 0.61f * h))
            drawCircle(ink.copy(alpha = 0.24f), sw * 0.45f, Offset(0.48f * w, 0.69f * h))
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
