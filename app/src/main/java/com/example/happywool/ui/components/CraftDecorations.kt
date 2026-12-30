package com.example.happywool.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CraftBlueDark
import com.example.ui.theme.CraftBlueLight
import com.example.ui.theme.CraftBluePrimary
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamCardBorder
import com.example.ui.theme.CreamStitch
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.GoldCoinDark
import com.example.ui.theme.GoldCoinLight
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.InkWarmBrown
import com.example.ui.theme.LinenSideEdge
import com.example.ui.theme.SageGreen
import com.example.ui.theme.SageGreenDark
import com.example.ui.theme.WoodDark
import com.example.ui.theme.WoodHighlight
import com.example.ui.theme.WoodMedium
import com.example.ui.theme.WoodPrimary
import com.example.ui.theme.WoodShadow

/**
 * Calm Scandinavian warm linen backdrop with subtle woven edge framing.
 */
@Composable
fun CraftStripedBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFF6F0E3), CreamBackground, Color(0xFFEDE3D1))
                )
            )
            .drawBehind {
                // Subtle delicate woven kraft border lines on far left/right
                val edgeW = 14.dp.toPx()
                drawRect(
                    color = LinenSideEdge.copy(alpha = 0.65f),
                    topLeft = Offset(0f, 0f),
                    size = Size(edgeW, size.height)
                )
                drawRect(
                    color = LinenSideEdge.copy(alpha = 0.65f),
                    topLeft = Offset(size.width - edgeW, 0f),
                    size = Size(edgeW, size.height)
                )
                // Fine linen grain hatch marks along edges
                val step = 12.dp.toPx()
                var y = 0f
                while (y < size.height) {
                    drawLine(
                        color = Color(0x186B5949),
                        start = Offset(0f, y),
                        end = Offset(edgeW, y + 6.dp.toPx()),
                        strokeWidth = 1f
                    )
                    drawLine(
                        color = Color(0x186B5949),
                        start = Offset(size.width - edgeW, y),
                        end = Offset(size.width, y + 6.dp.toPx()),
                        strokeWidth = 1f
                    )
                    y += step
                }
            },
        content = content
    )
}

@Composable
fun StitchedBluePanel(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .shadow(4.dp, shape, ambientColor = WoodShadow, spotColor = WoodShadow)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(CraftBlueLight, CraftBluePrimary, CraftBlueDark)
                )
            )
            .drawBehind {
                val inset = 5.dp.toPx()
                val r = (cornerRadius.toPx() - inset).coerceAtLeast(4f)
                drawRoundRect(
                    color = CreamStitch.copy(alpha = 0.85f),
                    topLeft = Offset(inset, inset),
                    size = Size(size.width - inset * 2f, size.height - inset * 2f),
                    cornerRadius = CornerRadius(r, r),
                    style = Stroke(
                        width = 1.6.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                    )
                )
            },
        content = content
    )
}

/**
 * Refined light-oak rounded tapestry frame matching the calm craft gallery screenshots,
 * with optional bottom shelf lip percentage label (e.g. "0%", "23%", "98%", "100%").
 */
@Composable
fun WoodFrameBox(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    frameThickness: Dp = 11.dp,
    glowing: Boolean = false,
    bottomRightLabel: String? = null,
    progressFraction: Float? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val outerShape = RoundedCornerShape(cornerRadius)
    val innerShape = RoundedCornerShape((cornerRadius - 6.dp).coerceAtLeast(6.dp))
    val hasFooter = bottomRightLabel != null || progressFraction != null
    Box(
        modifier = modifier
            .shadow(
                elevation = if (glowing) 16.dp else 10.dp,
                shape = outerShape,
                ambientColor = if (glowing) GoldCoinLight else WoodShadow.copy(alpha = 0.55f),
                spotColor = if (glowing) GoldCoin else WoodShadow.copy(alpha = 0.55f)
            )
            .clip(outerShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(WoodHighlight, WoodPrimary, WoodMedium)
                )
            )
            .border(
                width = 1.5.dp,
                color = if (glowing) GoldCoinLight else WoodDark.copy(alpha = 0.45f),
                shape = outerShape
            )
            .drawBehind {
                // Subtle horizontal oak wood grain lines
                val step = 7.dp.toPx()
                var y = step
                while (y < size.height) {
                    drawLine(
                        color = Color(0x145D3F22),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx()
                    )
                    y += step
                }
            }
            .padding(
                start = frameThickness,
                end = frameThickness,
                top = frameThickness,
                bottom = if (hasFooter) 7.dp else frameThickness
            )
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(innerShape)
                    .border(1.5.dp, WoodDark.copy(alpha = 0.35f), innerShape),
                content = content
            )
            if (hasFooter) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(WoodShadow.copy(alpha = 0.42f))
                    ) {
                        val fill = (progressFraction ?: 0f).coerceIn(0f, 1f)
                        if (fill > 0.01f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(fill)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(GoldCoin, SageGreen)
                                        )
                                    )
                            )
                        }
                    }
                    if (bottomRightLabel != null) {
                        Text(
                            text = bottomRightLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = CreamCard,
                            modifier = Modifier.testTag("canvas_frame_progress_text")
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CraftIconSquareButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    active: Boolean = true,
    tint: Color = InkCharcoal,
    containerColor: Color = CreamCard,
    testTag: String? = null
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .size(48.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .shadow(2.dp, shape, ambientColor = WoodShadow.copy(alpha = 0.25f))
                .clip(shape)
                .background(if (active) containerColor else Color(0xFFECE4D6))
                .border(1.2.dp, if (active) CreamCardBorder else Color(0xFFD5C7B0), shape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (active) tint else InkWarmBrown.copy(alpha = 0.55f),
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
fun CraftButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = SageGreen,
    shadowColor: Color = SageGreenDark,
    contentColor: Color = CreamCard,
    enabled: Boolean = true,
    testTag: String? = null,
    leadingContent: (@Composable () -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "craft_btn_scale"
    )
    val shape = RoundedCornerShape(16.dp)

    Box(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.55f
            }
            .heightIn(min = 50.dp)
            .clip(shape)
            .background(shadowColor)
            .padding(bottom = if (pressed) 1.dp else 4.dp)
            .clip(shape)
            .background(containerColor)
            .border(1.dp, Color.White.copy(alpha = 0.28f), shape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            leadingContent?.invoke()
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                maxLines = 1
            )
        }
    }
}

@Composable
fun CoinBadge(
    coins: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Canvas(modifier = Modifier.size(15.dp)) {
            drawCircle(GoldCoinDark)
            drawCircle(GoldCoin, radius = size.minDimension * 0.43f)
            drawCircle(
                GoldCoinLight,
                radius = size.minDimension * 0.22f,
                center = Offset(size.width * 0.36f, size.height * 0.36f)
            )
        }
        Text(
            text = coins.toString(),
            style = MaterialTheme.typography.labelMedium,
            color = InkCharcoal,
            maxLines = 1
        )
    }
}

@Composable
fun YarnBitsInlineBadge(
    bits: Int,
    showLabel: Boolean = false,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = SageGreen,
            modifier = Modifier.size(15.dp)
        )
        Text(
            text = if (showLabel) "$bits Bits" else bits.toString(),
            style = MaterialTheme.typography.labelMedium,
            color = InkCharcoal,
            maxLines = 1
        )
    }
}

@Composable
fun CraftBadgePill(
    text: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(GoldCoin)
            .border(1.dp, GoldCoinDark, CircleShape)
            .padding(horizontal = 7.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = InkCharcoal,
            maxLines = 1
        )
    }
}
