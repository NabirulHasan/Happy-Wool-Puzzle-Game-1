package com.example.happywool.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.happywool.model.YarnItem
import com.example.happywool.rendering.YarnSpoolVisual
import com.example.ui.theme.CreamCard
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.GoldCoinLight
import com.example.ui.theme.WoodDark
import com.example.ui.theme.WoodHighlight
import com.example.ui.theme.WoodPocketInner
import com.example.ui.theme.WoodPrimary
import com.example.ui.theme.WoodRecess
import com.example.ui.theme.WoodShadow

/**
 * Sleek honey-oak holding rail with recessed dark-walnut pockets, carved wooden
 * dot pegs, and pulsing golden pair-ready glow when 2 matching spools wait for a 3rd.
 */
@Composable
fun StorageRail(
    storageItems: List<YarnItem>,
    maxCapacity: Int,
    shakeToken: Long,
    modifier: Modifier = Modifier
) {
    val shakeOffset = remember { Animatable(0f) }
    val pairColors = remember(storageItems) {
        storageItems.groupingBy { it.color }.eachCount().filterValues { it >= 2 }.keys
    }
    val hasPair = pairColors.isNotEmpty()
    val pulseTransition = rememberInfiniteTransition(label = "storage_pair_pulse")
    val pairPulse by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 720, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pair_glow"
    )

    LaunchedEffect(shakeToken) {
        if (shakeToken > 0L) {
            listOf(14f, -14f, 10f, -10f, 5f, -5f, 0f).forEach { target ->
                shakeOffset.animateTo(target, tween(46))
            }
        }
    }

    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer { translationX = shakeOffset.value }
            .shadow(6.dp, shape, ambientColor = WoodShadow.copy(alpha = 0.45f), spotColor = WoodShadow.copy(alpha = 0.45f))
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(WoodHighlight, WoodPrimary, WoodDark)
                )
            )
            .border(1.2.dp, WoodDark.copy(alpha = 0.55f), shape)
            .padding(horizontal = 8.dp, vertical = 7.dp)
            .testTag("storage_rail")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (slotIndex in 0 until maxCapacity) {
                val item = storageItems.getOrNull(slotIndex)
                val isPairReady = item != null && item.color in pairColors
                val slotDesc = if (isPairReady && item != null) {
                    stringResource(R.string.storage_pair_ready_desc, item.color.displayName)
                } else {
                    stringResource(R.string.storage_slot_desc, slotIndex + 1)
                }
                val activeBorder = if (hasPair && isPairReady) {
                    GoldCoinLight.copy(alpha = 0.55f + 0.45f * pairPulse)
                } else {
                    WoodShadow.copy(alpha = 0.55f)
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(WoodPocketInner, WoodRecess)
                            )
                        )
                        .border(
                            width = if (isPairReady) 2.dp else 1.dp,
                            color = activeBorder,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .semantics { contentDescription = slotDesc }
                        .testTag("storage_slot_$slotIndex"),
                    contentAlignment = Alignment.Center
                ) {
                    // Subtle carved recessed center peg dot
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Color(0x662B190B))
                    )
                    AnimatedContent(
                        targetState = item,
                        transitionSpec = {
                            (scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn())
                                .togetherWith(scaleOut() + fadeOut())
                        },
                        label = "storage_slot_content"
                    ) { current ->
                        if (current != null) {
                            val currentPair = current.color in pairColors
                            YarnSpoolVisual(
                                color = current.color,
                                sizeDp = 40.dp,
                                highlighted = currentPair,
                                showAccessibilityPip = true,
                                modifier = Modifier.graphicsLayer {
                                    if (currentPair) {
                                        val s = 1f + 0.06f * pairPulse
                                        scaleX = s
                                        scaleY = s
                                    }
                                }
                            )
                        }
                    }
                    if (isPairReady) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(GoldCoin)
                                .border(1.dp, CreamCard, CircleShape)
                        )
                    }
                }
            }
        }
    }
}
