package com.example.happywool.rendering

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.happywool.model.YarnColor
import com.example.ui.theme.WoodDark
import com.example.ui.theme.WoodHighlight
import com.example.ui.theme.WoodPrimary
import com.example.ui.theme.WoodShadow

@Composable
fun YarnSpoolVisual(
    color: YarnColor,
    modifier: Modifier = Modifier,
    sizeDp: Dp = 46.dp,
    rotationDeg: Float = 0f,
    highlighted: Boolean = false,
    showAccessibilityPip: Boolean = true,
    isMystery: Boolean = false
) {
    Canvas(
        modifier = modifier
            .size(sizeDp)
            .graphicsLayer { rotationZ = rotationDeg }
    ) {
        if (isMystery) {
            drawMysteryYarnSpool(highlighted = highlighted)
        } else {
            drawYarnSpool(color = color, highlighted = highlighted, showPip = showAccessibilityPip)
        }
    }
}

@Composable
fun YarnSpool(
    color: YarnColor,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    visualSize: Dp = 46.dp,
    contentDesc: String = "${color.displayName} yarn spool"
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.12f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "spool_scale"
    )
    val interaction = remember { MutableInteractionSource() }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .semantics { contentDescription = contentDesc }
            .clickable(
                enabled = enabled,
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
    ) {
        YarnSpoolVisual(
            color = color,
            sizeDp = visualSize,
            highlighted = selected,
            modifier = Modifier.graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.72f
            }
        )
    }
}

private fun DrawScope.drawMysteryYarnSpool(highlighted: Boolean) {
    val w = size.width
    val h = size.height

    // Soft ground shadow
    drawOval(
        color = Color(0x382D1A0B),
        topLeft = Offset(w * 0.14f, h * 0.80f),
        size = Size(w * 0.72f, h * 0.15f)
    )

    if (highlighted) {
        drawRoundRect(
            color = Color(0xBBFFE47A),
            topLeft = Offset(w * 0.06f, h * 0.04f),
            size = Size(w * 0.88f, h * 0.88f),
            cornerRadius = CornerRadius(w * 0.24f, w * 0.24f)
        )
    }

    val capHeight = h * 0.17f
    val capLeft = w * 0.12f
    val capWidth = w * 0.76f
    val bodyTop = h * 0.18f
    val bodyBottom = h * 0.74f
    val bodyLeft = w * 0.19f
    val bodyWidth = w * 0.62f

    // Kraft linen wrap body
    val linenBrush = Brush.horizontalGradient(
        colorStops = arrayOf(
            0.0f to Color(0xFF9E8A72),
            0.30f to Color(0xFFCBBBA4),
            0.52f to Color(0xFFE0D3BF),
            0.80f to Color(0xFFC3B29A),
            1.0f to Color(0xFF94806A)
        ),
        startX = bodyLeft,
        endX = bodyLeft + bodyWidth
    )
    drawRoundRect(
        brush = linenBrush,
        topLeft = Offset(bodyLeft, bodyTop),
        size = Size(bodyWidth, bodyBottom - bodyTop),
        cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
    )

    // Crossed twine lines
    val twineColor = Color(0x996B4B2E)
    val twineWidth = (h * 0.032f).coerceAtLeast(1.4f)
    drawLine(twineColor, Offset(bodyLeft, bodyTop + (bodyBottom - bodyTop) * 0.28f), Offset(bodyLeft + bodyWidth, bodyTop + (bodyBottom - bodyTop) * 0.72f), strokeWidth = twineWidth, cap = StrokeCap.Round)
    drawLine(twineColor, Offset(bodyLeft + bodyWidth, bodyTop + (bodyBottom - bodyTop) * 0.28f), Offset(bodyLeft, bodyTop + (bodyBottom - bodyTop) * 0.72f), strokeWidth = twineWidth, cap = StrokeCap.Round)

    // Wooden caps
    val woodBrush = Brush.horizontalGradient(
        colors = listOf(WoodDark, WoodPrimary, WoodHighlight, WoodPrimary, WoodShadow),
        startX = capLeft,
        endX = capLeft + capWidth
    )
    drawRoundRect(woodBrush, Offset(capLeft, bodyBottom - h * 0.03f), Size(capWidth, capHeight), CornerRadius(capHeight * 0.55f, capHeight * 0.55f))
    drawRoundRect(WoodShadow.copy(alpha = 0.65f), Offset(capLeft, bodyBottom - h * 0.03f), Size(capWidth, capHeight), CornerRadius(capHeight * 0.55f, capHeight * 0.55f), style = Stroke(1.6f))
    drawRoundRect(woodBrush, Offset(capLeft, h * 0.07f), Size(capWidth, capHeight), CornerRadius(capHeight * 0.55f, capHeight * 0.55f))
    drawRoundRect(WoodShadow.copy(alpha = 0.65f), Offset(capLeft, h * 0.07f), Size(capWidth, capHeight), CornerRadius(capHeight * 0.55f, capHeight * 0.55f), style = Stroke(1.6f))

    // Center badge with '?' glyph drawn cleanly as vector arcs
    val cx = w * 0.50f
    val cy = (bodyTop + bodyBottom) * 0.50f
    val badgeR = minOf(w, h) * 0.165f
    drawCircle(Color(0xFFFAF3E6), radius = badgeR, center = Offset(cx, cy))
    drawCircle(Color(0xFF7D5A3B), radius = badgeR, center = Offset(cx, cy), style = Stroke(width = 1.6f))
    val qColor = Color(0xFF5D4029)
    val qStroke = (minOf(w, h) * 0.045f).coerceAtLeast(1.8f)
    drawArc(
        color = qColor,
        startAngle = 200f,
        sweepAngle = 225f,
        useCenter = false,
        topLeft = Offset(cx - badgeR * 0.42f, cy - badgeR * 0.58f),
        size = Size(badgeR * 0.84f, badgeR * 0.68f),
        style = Stroke(width = qStroke, cap = StrokeCap.Round)
    )
    drawLine(
        color = qColor,
        start = Offset(cx + badgeR * 0.04f, cy + badgeR * 0.02f),
        end = Offset(cx, cy + badgeR * 0.28f),
        strokeWidth = qStroke,
        cap = StrokeCap.Round
    )
    drawCircle(
        color = qColor,
        radius = qStroke * 0.62f,
        center = Offset(cx, cy + badgeR * 0.56f)
    )
}

private fun DrawScope.drawYarnSpool(
    color: YarnColor,
    highlighted: Boolean,
    showPip: Boolean
) {
    val w = size.width
    val h = size.height

    // Soft ground shadow
    drawOval(
        color = Color(0x382D1A0B),
        topLeft = Offset(w * 0.14f, h * 0.80f),
        size = Size(w * 0.72f, h * 0.15f)
    )

    // Selection glow ring
    if (highlighted) {
        drawRoundRect(
            color = Color(0xBBFFE47A),
            topLeft = Offset(w * 0.06f, h * 0.04f),
            size = Size(w * 0.88f, h * 0.88f),
            cornerRadius = CornerRadius(w * 0.24f, w * 0.24f)
        )
    }

    val capHeight = h * 0.17f
    val capLeft = w * 0.12f
    val capWidth = w * 0.76f
    val bodyTop = h * 0.18f
    val bodyBottom = h * 0.74f
    val bodyLeft = w * 0.19f
    val bodyWidth = w * 0.62f

    // Cylindrical yarn body gradient
    val yarnBrush = Brush.horizontalGradient(
        colorStops = arrayOf(
            0.0f to color.shadowColor,
            0.28f to color.baseColor,
            0.46f to color.highlightColor,
            0.78f to color.baseColor,
            1.0f to color.shadowColor
        ),
        startX = bodyLeft,
        endX = bodyLeft + bodyWidth
    )
    drawRoundRect(
        brush = yarnBrush,
        topLeft = Offset(bodyLeft, bodyTop),
        size = Size(bodyWidth, bodyBottom - bodyTop),
        cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
    )

    // Visible yarn strand wraps for strong fabric texture
    val wrapCount = 7
    val wrapSpacing = (bodyBottom - bodyTop) / (wrapCount + 0.6f)
    for (i in 1..wrapCount) {
        val y = bodyTop + i * wrapSpacing
        drawLine(
            color = color.shadowColor.copy(alpha = 0.50f),
            start = Offset(bodyLeft + 1f, y),
            end = Offset(bodyLeft + bodyWidth - 1f, y + wrapSpacing * 0.16f),
            strokeWidth = (h * 0.028f).coerceAtLeast(1.3f),
            cap = StrokeCap.Round
        )
        drawLine(
            color = color.highlightColor.copy(alpha = 0.55f),
            start = Offset(bodyLeft + w * 0.12f, y - wrapSpacing * 0.18f),
            end = Offset(bodyLeft + w * 0.42f, y - wrapSpacing * 0.10f),
            strokeWidth = (h * 0.022f).coerceAtLeast(1f),
            cap = StrokeCap.Round
        )
    }

    // Bottom wooden disk cap
    val woodBrush = Brush.horizontalGradient(
        colors = listOf(WoodDark, WoodPrimary, WoodHighlight, WoodPrimary, WoodShadow),
        startX = capLeft,
        endX = capLeft + capWidth
    )
    drawRoundRect(
        brush = woodBrush,
        topLeft = Offset(capLeft, bodyBottom - h * 0.03f),
        size = Size(capWidth, capHeight),
        cornerRadius = CornerRadius(capHeight * 0.55f, capHeight * 0.55f)
    )
    drawRoundRect(
        color = WoodShadow.copy(alpha = 0.65f),
        topLeft = Offset(capLeft, bodyBottom - h * 0.03f),
        size = Size(capWidth, capHeight),
        cornerRadius = CornerRadius(capHeight * 0.55f, capHeight * 0.55f),
        style = Stroke(width = 1.6f)
    )

    // Top wooden disk cap
    drawRoundRect(
        brush = woodBrush,
        topLeft = Offset(capLeft, h * 0.07f),
        size = Size(capWidth, capHeight),
        cornerRadius = CornerRadius(capHeight * 0.55f, capHeight * 0.55f)
    )
    // Inner top hole detail
    drawOval(
        color = WoodShadow.copy(alpha = 0.55f),
        topLeft = Offset(w * 0.40f, h * 0.105f),
        size = Size(w * 0.20f, h * 0.05f)
    )
    drawRoundRect(
        color = WoodShadow.copy(alpha = 0.65f),
        topLeft = Offset(capLeft, h * 0.07f),
        size = Size(capWidth, capHeight),
        cornerRadius = CornerRadius(capHeight * 0.55f, capHeight * 0.55f),
        style = Stroke(width = 1.6f)
    )

    // Cute dangling wool tail for organic craft feel
    drawLine(
        color = color.shadowColor.copy(alpha = 0.85f),
        start = Offset(bodyLeft + bodyWidth * 0.88f, bodyBottom - h * 0.16f),
        end = Offset(bodyLeft + bodyWidth + w * 0.06f, bodyBottom - h * 0.04f),
        strokeWidth = (h * 0.038f).coerceAtLeast(1.8f),
        cap = StrokeCap.Round
    )

    // Subtle colorblind-friendly embossed center pip on spool face
    if (showPip) {
        val pipColor = Color.White.copy(alpha = 0.86f)
        val cx = w * 0.50f
        val cy = (bodyTop + bodyBottom) * 0.50f
        val r = (minOf(w, h) * 0.065f).coerceAtLeast(2.2f)
        when (color) {
            YarnColor.YELLOW -> drawCircle(pipColor, r, Offset(cx, cy))
            YarnColor.GREEN -> drawLine(pipColor, Offset(cx - r, cy + r * 0.5f), Offset(cx, cy - r), strokeWidth = 2.2f, cap = StrokeCap.Round).also {
                drawLine(pipColor, Offset(cx + r, cy + r * 0.5f), Offset(cx, cy - r), strokeWidth = 2.2f, cap = StrokeCap.Round)
            }
            YarnColor.BLUE -> drawRect(pipColor, Offset(cx - r * 0.7f, cy - r * 0.7f), Size(r * 1.4f, r * 1.4f))
            YarnColor.PINK -> drawCircle(pipColor, r * 0.7f, Offset(cx, cy), style = Stroke(2.2f))
            YarnColor.PURPLE -> drawLine(pipColor, Offset(cx - r, cy), Offset(cx + r, cy), strokeWidth = 2.2f, cap = StrokeCap.Round).also {
                drawLine(pipColor, Offset(cx, cy - r), Offset(cx, cy + r), strokeWidth = 2.2f, cap = StrokeCap.Round)
            }
            YarnColor.ORANGE -> drawRect(pipColor, Offset(cx - r, cy - r * 0.45f), Size(r * 2f, r * 0.9f))
            YarnColor.RED -> drawLine(pipColor, Offset(cx - r * 0.8f, cy - r * 0.8f), Offset(cx + r * 0.8f, cy + r * 0.8f), strokeWidth = 2.2f, cap = StrokeCap.Round)
            YarnColor.BROWN -> drawCircle(pipColor, r * 0.65f, Offset(cx - r * 0.6f, cy)).also {
                drawCircle(pipColor, r * 0.65f, Offset(cx + r * 0.6f, cy))
            }
            YarnColor.TEAL -> drawLine(pipColor, Offset(cx - r, cy + r * 0.4f), Offset(cx + r, cy - r * 0.4f), strokeWidth = 2.2f, cap = StrokeCap.Round)
            YarnColor.CREAM -> drawCircle(Color(0x885D4635), r * 0.75f, Offset(cx, cy), style = Stroke(2f))
        }
    }
}

@Composable
fun YarnBallIcon(
    modifier: Modifier = Modifier,
    sizeDp: Dp = 26.dp,
    primaryColor: Color = Color(0xFFF27EA6),
    secondaryColor: Color = Color(0xFFF6CF42),
    accentColor: Color = Color(0xFF4F9BE8)
) {
    Canvas(modifier = modifier.size(sizeDp)) {
        val r = minOf(size.width, size.height) * 0.44f
        val c = center
        drawCircle(color = primaryColor, radius = r, center = c)
        drawArc(
            color = secondaryColor,
            startAngle = -55f,
            sweepAngle = 120f,
            useCenter = false,
            topLeft = Offset(c.x - r * 0.85f, c.y - r * 0.85f),
            size = Size(r * 1.7f, r * 1.7f),
            style = Stroke(width = r * 0.28f, cap = StrokeCap.Round)
        )
        drawArc(
            color = accentColor,
            startAngle = 95f,
            sweepAngle = 120f,
            useCenter = false,
            topLeft = Offset(c.x - r * 0.75f, c.y - r * 0.75f),
            size = Size(r * 1.5f, r * 1.5f),
            style = Stroke(width = r * 0.24f, cap = StrokeCap.Round)
        )
        drawCircle(
            color = Color(0x452D2520),
            radius = r,
            center = c,
            style = Stroke(width = 1.6f)
        )
    }
}

/**
 * Plush animated yarn ball with twisted wound wool strands, subtle sheen,
 * curly yarn tail, and gentle bobbing/rocking motion.
 */
@Composable
fun AnimatedYarnBall(
    color: YarnColor,
    modifier: Modifier = Modifier,
    sizeDp: Dp = 32.dp,
    phaseOffsetMs: Int = 0,
    bobAmplitudePx: Float = 5f,
    highlighted: Boolean = false
) {
    val transition = rememberInfiniteTransition(label = "yarn_ball_${color.name}_$phaseOffsetMs")
    val bob by transition.animateFloat(
        initialValue = -bobAmplitudePx,
        targetValue = bobAmplitudePx,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1550, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = androidx.compose.animation.core.StartOffset(phaseOffsetMs)
        ),
        label = "yarn_ball_bob"
    )
    val tilt by transition.animateFloat(
        initialValue = -9f,
        targetValue = 9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = androidx.compose.animation.core.StartOffset(phaseOffsetMs / 2)
        ),
        label = "yarn_ball_tilt"
    )

    Canvas(
        modifier = modifier
            .size(sizeDp)
            .graphicsLayer {
                translationY = bob
                rotationZ = tilt
            }
    ) {
        drawPlushYarnBall(color = color, highlighted = highlighted)
    }
}

fun DrawScope.drawPlushYarnBall(
    color: YarnColor,
    highlighted: Boolean = false
) {
    val w = size.width
    val h = size.height
    val r = minOf(w, h) * 0.40f
    val c = Offset(w * 0.50f, h * 0.48f)

    // Soft drop shadow
    drawOval(
        color = Color(0x302D1A0B),
        topLeft = Offset(c.x - r * 0.78f, c.y + r * 0.82f),
        size = Size(r * 1.56f, r * 0.34f)
    )

    if (highlighted) {
        drawCircle(
            color = Color(0x66FFE47A),
            radius = r * 1.24f,
            center = c
        )
    }

    // Curly loose yarn tail
    val tailStroke = (r * 0.16f).coerceAtLeast(1.8f)
    drawArc(
        color = color.shadowColor.copy(alpha = 0.85f),
        startAngle = 15f,
        sweepAngle = 155f,
        useCenter = false,
        topLeft = Offset(c.x + r * 0.32f, c.y + r * 0.38f),
        size = Size(r * 0.68f, r * 0.52f),
        style = Stroke(width = tailStroke, cap = StrokeCap.Round)
    )

    // Spherical plush wool body
    val bodyBrush = Brush.radialGradient(
        colorStops = arrayOf(
            0.0f to color.highlightColor,
            0.55f to color.baseColor,
            1.0f to color.shadowColor
        ),
        center = Offset(c.x - r * 0.28f, c.y - r * 0.28f),
        radius = r * 1.45f
    )
    drawCircle(brush = bodyBrush, radius = r, center = c)

    // Layered wound yarn arcs simulating hand-rolled skeins
    val strandWidth = (r * 0.15f).coerceAtLeast(1.4f)
    val darkStrand = color.shadowColor.copy(alpha = 0.48f)
    val lightStrand = color.highlightColor.copy(alpha = 0.65f)
    drawArc(
        color = darkStrand,
        startAngle = -65f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(c.x - r * 0.90f, c.y - r * 0.72f),
        size = Size(r * 1.80f, r * 1.44f),
        style = Stroke(width = strandWidth, cap = StrokeCap.Round)
    )
    drawArc(
        color = lightStrand,
        startAngle = 125f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(c.x - r * 0.78f, c.y - r * 0.84f),
        size = Size(r * 1.56f, r * 1.56f),
        style = Stroke(width = strandWidth * 0.9f, cap = StrokeCap.Round)
    )
    drawArc(
        color = darkStrand,
        startAngle = 25f,
        sweepAngle = 135f,
        useCenter = false,
        topLeft = Offset(c.x - r * 0.85f, c.y - r * 0.25f),
        size = Size(r * 1.70f, r * 0.98f),
        style = Stroke(width = strandWidth * 0.85f, cap = StrokeCap.Round)
    )
    // Specular knit highlight dot
    drawCircle(
        color = Color.White.copy(alpha = 0.42f),
        radius = r * 0.20f,
        center = Offset(c.x - r * 0.30f, c.y - r * 0.30f)
    )
    // Soft rim outline
    drawCircle(
        color = color.shadowColor.copy(alpha = 0.55f),
        radius = r,
        center = c,
        style = Stroke(width = (r * 0.08f).coerceAtLeast(1.2f))
    )
}

