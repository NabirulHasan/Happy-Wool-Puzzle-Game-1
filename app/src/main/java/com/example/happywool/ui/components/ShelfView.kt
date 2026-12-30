package com.example.happywool.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.happywool.model.YarnColor
import com.example.happywool.model.YarnItem
import com.example.happywool.rendering.YarnSpoolVisual
import com.example.ui.theme.CreamCardBorder
import com.example.ui.theme.InkWarmBrown
import com.example.ui.theme.WoodDark
import com.example.ui.theme.WoodHighlight
import com.example.ui.theme.WoodPrimary
import com.example.ui.theme.WoodShadow

private const val SHELF_COLUMN_COUNT = 6

/**
 * Stacked wooden craft shelf matching the user's reference screenshot:
 * 6 neat vertical columns resting on a single honey-oak bottom ledge.
 * Each column displays ONE vibrant front spool with up to 2 smaller muted
 * spools peeking vertically behind it ("ek ke peeche ek").
 *
 * Tapping a column removes ONLY its single front spool; the next queued
 * spool behind it slides down smoothly to take the front slot and the "+N"
 * count decrements one by one.
 */
@Composable
fun ShelfView(
    shelfItems: List<YarnItem>,
    highlightedIds: Set<Int>,
    interactionEnabled: Boolean,
    onYarnClick: (YarnItem) -> Unit,
    modifier: Modifier = Modifier,
    levelKey: Int = 0,
    storageMatchColors: Set<YarnColor> = emptySet()
) {
    // Stable column assignment by item ID so tapping one spool never shifts other columns.
    val columns = remember(shelfItems, levelKey) {
        val visible = shelfItems.filter { !it.isRemoved }.sortedBy { it.id }
        val grouped = Array(SHELF_COLUMN_COUNT) { mutableListOf<YarnItem>() }
        visible.forEach { item ->
            val col = item.id.mod(SHELF_COLUMN_COUNT)
            grouped[col].add(item)
        }
        grouped.map { it.toList() }
    }

    val trayShape = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(4.dp, trayShape, ambientColor = WoodShadow.copy(alpha = 0.25f))
            .clip(trayShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFE7DCC8), Color(0xFFF1E8D7), Color(0xFFE4D8C1))
                )
            )
            .border(1.2.dp, CreamCardBorder, trayShape)
            .padding(start = 6.dp, end = 6.dp, top = 10.dp, bottom = 9.dp)
            .testTag("yarn_shelf")
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                columns.forEachIndexed { colIndex, colItems ->
                    StackedSpoolColumn(
                        columnIndex = colIndex,
                        items = colItems,
                        highlightedIds = highlightedIds,
                        storageMatchColors = storageMatchColors,
                        interactionEnabled = interactionEnabled,
                        onFrontSpoolClick = onYarnClick,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Single continuous honey-oak wooden bottom ledge directly under all 6 columns
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .shadow(2.dp, RoundedCornerShape(5.dp))
                    .clip(RoundedCornerShape(5.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(WoodHighlight, WoodPrimary, WoodDark)
                        )
                    )
            )
        }
    }
}

@Composable
private fun StackedSpoolColumn(
    columnIndex: Int,
    items: List<YarnItem>,
    highlightedIds: Set<Int>,
    storageMatchColors: Set<YarnColor>,
    interactionEnabled: Boolean,
    onFrontSpoolClick: (YarnItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val frontItem = items.firstOrNull()
    val waitingCount = (items.size - 1).coerceAtLeast(0)
    val hiddenHasHint = items.drop(1).any { it.id in highlightedIds }
    val completesTriple = frontItem != null && !frontItem.isMystery && frontItem.color in storageMatchColors

    val idleTransition = rememberInfiniteTransition(label = "shelf_col_bob_$columnIndex")
    val idleBob by idleTransition.animateFloat(
        initialValue = -1.8f,
        targetValue = 1.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(columnIndex * 180)
        ),
        label = "bob_$columnIndex"
    )
    val idleSway by idleTransition.animateFloat(
        initialValue = -2.2f,
        targetValue = 2.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(columnIndex * 140)
        ),
        label = "sway_$columnIndex"
    )

    val slotDesc = when {
        frontItem == null -> "Empty shelf column ${columnIndex + 1}"
        completesTriple -> stringResource(R.string.shelf_match_ready_desc, frontItem.color.displayName)
        frontItem.isMystery && waitingCount > 0 ->
            stringResource(R.string.yarn_mystery_spool_desc) + ", $waitingCount waiting behind"
        frontItem.isMystery -> stringResource(R.string.yarn_mystery_spool_desc)
        waitingCount > 0 ->
            stringResource(R.string.yarn_spool_desc, frontItem.color.displayName) + ", $waitingCount waiting behind"
        else -> stringResource(R.string.yarn_spool_desc, frontItem.color.displayName)
    }

    val clickableModifier = if (frontItem != null) {
        Modifier
            .minimumInteractiveComponentSize()
            .semantics { contentDescription = slotDesc }
            .clickable(enabled = interactionEnabled) { onFrontSpoolClick(frontItem) }
    } else {
        Modifier.testTag("shelf_col_empty_$columnIndex")
    }

    Column(
        modifier = modifier
            .then(clickableModifier)
            .testTag("shelf_col_$columnIndex"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        // Vertical stack container: holds up to 2 soft peek spools behind the vibrant front spool
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            if (frontItem != null) {
                AnimatedContent(
                    targetState = items,
                    transitionSpec = {
                        (slideInVertically(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        ) { -it / 4 } + fadeIn(tween(150)))
                            .togetherWith(scaleOut(tween(130), targetScale = 0.72f) + fadeOut(tween(120)))
                    },
                    contentKey = { list -> list.firstOrNull()?.id ?: -1 },
                    label = "stacked_column_$columnIndex"
                ) { currentStack ->
                    val curFront = currentStack.firstOrNull()
                    val back1 = currentStack.getOrNull(1)
                    val back2 = currentStack.getOrNull(2)

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(104.dp),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        // Furthest visible peek spool in the stack (back2)
                        if (back2 != null) {
                            Box(
                                modifier = Modifier
                                    .offset(y = (-52).dp)
                                    .alpha(0.58f),
                                contentAlignment = Alignment.Center
                            ) {
                                YarnSpoolVisual(
                                    color = back2.color,
                                    sizeDp = 31.dp,
                                    highlighted = back2.id in highlightedIds,
                                    isMystery = back2.isMystery,
                                    showAccessibilityPip = false
                                )
                                // Warm linen haze so the stack clearly recedes backward
                                Box(
                                    modifier = Modifier
                                        .width(26.dp)
                                        .height(26.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0x45E5D8C1))
                                )
                            }
                        }

                        // Middle peek spool directly behind the front spool (back1)
                        if (back1 != null) {
                            Box(
                                modifier = Modifier
                                    .offset(y = (-28).dp)
                                    .alpha(0.76f),
                                contentAlignment = Alignment.Center
                            ) {
                                YarnSpoolVisual(
                                    color = back1.color,
                                    sizeDp = 37.dp,
                                    highlighted = back1.id in highlightedIds,
                                    isMystery = back1.isMystery,
                                    showAccessibilityPip = false
                                )
                                Box(
                                    modifier = Modifier
                                        .width(30.dp)
                                        .height(30.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0x2AE5D8C1))
                                )
                            }
                        }

                        // Vibrant, tappable front spool with gentle cozy idle motion and match-ready halo
                        if (curFront != null) {
                            val isTripleTarget = !curFront.isMystery && curFront.color in storageMatchColors
                            YarnSpoolVisual(
                                color = curFront.color,
                                sizeDp = 44.dp,
                                highlighted = curFront.id in highlightedIds || isTripleTarget,
                                isMystery = curFront.isMystery,
                                showAccessibilityPip = true,
                                modifier = Modifier
                                    .padding(bottom = 1.dp)
                                    .graphicsLayer {
                                        translationY = if (isTripleTarget) idleBob * 2.4f - 2.5f else idleBob
                                        rotationZ = if (isTripleTarget) idleSway * 1.6f else idleSway
                                        val s = if (isTripleTarget) 1.07f else 1f
                                        scaleX = s
                                        scaleY = s
                                    }
                                    .testTag("yarn_spool_${curFront.id}")
                            )
                        }
                    }
                }
            }
        }

        // Subtle "+N" counter directly underneath each column matching the reference image
        Box(
            modifier = Modifier
                .height(18.dp)
                .padding(top = 1.dp),
            contentAlignment = Alignment.Center
        ) {
            if (waitingCount > 0) {
                Text(
                    text = if (hiddenHasHint) "• +$waitingCount" else "+$waitingCount",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (hiddenHasHint) Color(0xFFB7791F) else InkWarmBrown,
                    maxLines = 1,
                    modifier = Modifier.testTag("shelf_col_count_$columnIndex")
                )
            } else {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
