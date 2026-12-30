package com.example.happywool.rendering

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.happywool.model.ActiveThreadAnimation
import kotlin.math.PI
import kotlin.math.sin

/**
 * Animates a flexible organic yarn strand unwinding from the active working spool
 * up into the knitted artwork canvas region.
 */
@Composable
fun ThreadAnimationOverlay(
    activeThread: ActiveThreadAnimation?,
    startPointProvider: () -> Offset?,
    targetPointProvider: (ActiveThreadAnimation) -> Offset?,
    modifier: Modifier = Modifier
) {
    val progress = remember(activeThread?.id) { Animatable(0f) }

    LaunchedEffect(activeThread?.id) {
        if (activeThread != null) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 820, easing = FastOutSlowInEasing)
            )
        }
    }

    if (activeThread == null) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val start = startPointProvider() ?: Offset(size.width * 0.5f, size.height * 0.48f)
        val end = targetPointProvider(activeThread) ?: Offset(size.width * 0.5f, size.height * 0.24f)
        val t = progress.value

        // Phase 0..0.68: strand travels outward; 0.68..1.0: retracts cleanly
        val drawStart = if (t > 0.68f) ((t - 0.68f) / 0.32f) else 0f
        val drawEnd = (t / 0.68f).coerceAtMost(1f)
        if (drawEnd <= drawStart + 0.01f) return@Canvas

        val sway = sin(t * PI * 3.0).toFloat() * 34f
        val ctrl1 = Offset(
            x = start.x + (end.x - start.x) * 0.25f + sway,
            y = start.y + (end.y - start.y) * 0.35f
        )
        val ctrl2 = Offset(
            x = start.x + (end.x - start.x) * 0.72f - sway * 0.8f,
            y = start.y + (end.y - start.y) * 0.65f
        )

        val fullPath = Path().apply {
            moveTo(start.x, start.y)
            cubicTo(ctrl1.x, ctrl1.y, ctrl2.x, ctrl2.y, end.x, end.y)
        }
        val measure = PathMeasure().apply { setPath(fullPath, false) }
        val totalLen = measure.length
        if (totalLen <= 1f) return@Canvas

        val segment = Path()
        measure.getSegment(totalLen * drawStart, totalLen * drawEnd, segment, true)

        // Subtle strand shadow
        drawPath(
            path = segment,
            color = Color(0x3D2B1B0E),
            style = Stroke(width = 13f, cap = StrokeCap.Round)
        )
        // Base yarn color
        drawPath(
            path = segment,
            color = activeThread.color.baseColor,
            style = Stroke(width = 9.5f, cap = StrokeCap.Round)
        )
        // Highlighted fiber core
        drawPath(
            path = segment,
            color = activeThread.color.highlightColor.copy(alpha = 0.85f),
            style = Stroke(width = 3.6f, cap = StrokeCap.Round)
        )

        // Leading needle-like stitch spark
        val tipPos = measure.getPosition(totalLen * drawEnd)
        if (tipPos != Offset.Unspecified) {
            drawCircle(color = activeThread.color.highlightColor, radius = 9f, center = tipPos)
            drawCircle(color = Color.White, radius = 4.2f, center = tipPos)
        }
    }
}
