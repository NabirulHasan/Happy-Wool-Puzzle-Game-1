package com.example.happywool.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.happywool.model.ArtworkRegionState
import com.example.happywool.model.LevelData
import com.example.happywool.model.YarnColor
import com.example.happywool.rendering.ConfettiOverlay
import com.example.happywool.rendering.KnittedArtworkCanvas
import com.example.happywool.rendering.YarnBallIcon
import com.example.happywool.rendering.drawStarParticle
import com.example.happywool.rendering.drawWoolenButton
import com.example.happywool.ui.components.CoinBadge
import com.example.happywool.ui.components.CraftBadgePill
import com.example.happywool.ui.components.CraftButton
import com.example.happywool.ui.components.WoodFrameBox
import com.example.ui.theme.CoralButton
import com.example.ui.theme.CoralButtonDark
import com.example.ui.theme.CraftBlueDark
import com.example.ui.theme.CraftBluePrimary
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamCardBorder
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.GoldCoinDark
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.InkWarmBrown
import com.example.ui.theme.OverlayScrim
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenDark
import kotlinx.coroutines.delay

@Composable
fun VictoryOverlay(
    level: LevelData,
    regionStates: List<ArtworkRegionState>,
    yarnBitsEarned: Int,
    coinsEarned: Int,
    bonusClaimed: Boolean,
    isAllLevelsComplete: Boolean,
    onNextLevel: () -> Unit,
    onClaimTripleBonus: () -> Unit,
    onReplay: () -> Unit,
    modifier: Modifier = Modifier,
    isDailyMode: Boolean = false,
    dailyBonusBitsEarned: Int = 0,
    comboBonusCoins: Int = 0
) {
    var showConfetti by remember { mutableStateOf(false) }
    var showBanner by remember { mutableStateOf(false) }
    var showFrame by remember { mutableStateOf(false) }
    var showRewards by remember { mutableStateOf(false) }
    var showButtons by remember { mutableStateOf(false) }

    LaunchedEffect(level.id, coinsEarned) {
        delay(80)
        showConfetti = true
        delay(70)
        showBanner = true
        delay(140)
        showFrame = true
        delay(180)
        showRewards = true
        delay(180)
        showButtons = true
    }

    val floatTransition = rememberInfiniteTransition(label = "victory_float")
    val buttonFloatY by floatTransition.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "button_bob_y"
    )
    val buttonTilt by floatTransition.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "button_tilt"
    )
    val starScale by floatTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "star_pulse"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(OverlayScrim)
            .testTag("victory_overlay"),
        contentAlignment = Alignment.Center
    ) {
        if (showConfetti) {
            ConfettiOverlay()
        }

        Column(
            modifier = Modifier
                .widthIn(max = 380.dp)
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Knitted "Well Done!" Banner flanked by twinkling stars
            AnimatedVisibility(
                visible = showBanner,
                enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Canvas(
                        modifier = Modifier
                            .size(28.dp)
                            .graphicsLayer {
                                scaleX = starScale
                                scaleY = starScale
                                rotationZ = -buttonTilt
                            }
                            .testTag("victory_star_left")
                    ) {
                        drawStarParticle(
                            center = Offset(size.width / 2f, size.height / 2f),
                            outerRadius = size.minDimension * 0.46f,
                            color = Color(0xFFFFE57F),
                            outlineColor = Color(0xFFD6A832)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .shadow(10.dp, RoundedCornerShape(24.dp))
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(GoldCoin, GoldCoinDark.copy(alpha = 0.9f), GoldCoin)
                                )
                            )
                            .border(2.5.dp, CreamCard, RoundedCornerShape(24.dp))
                            .padding(horizontal = 24.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.victory_banner),
                            style = MaterialTheme.typography.displayMedium,
                            color = InkCharcoal,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("victory_banner_text")
                        )
                    }
                    Canvas(
                        modifier = Modifier
                            .size(28.dp)
                            .graphicsLayer {
                                scaleX = starScale
                                scaleY = starScale
                                rotationZ = buttonTilt
                            }
                            .testTag("victory_star_right")
                    ) {
                        drawStarParticle(
                            center = Offset(size.width / 2f, size.height / 2f),
                            outerRadius = size.minDimension * 0.46f,
                            color = Color(0xFFFFE57F),
                            outlineColor = Color(0xFFD6A832)
                        )
                    }
                }
            }

            // Glowing completed artwork inside wooden frame with floating woolen buttons
            AnimatedVisibility(
                visible = showFrame,
                enter = scaleIn(spring(dampingRatio = Spring.DampingRatioLowBouncy)) + fadeIn()
            ) {
                Box(contentAlignment = Alignment.Center) {
                    WoodFrameBox(
                        glowing = true,
                        cornerRadius = 22.dp,
                        frameThickness = 10.dp,
                        modifier = Modifier
                            .width(210.dp)
                            .aspectRatio(1f)
                    ) {
                        KnittedArtworkCanvas(
                            level = level,
                            regionStates = regionStates,
                            highlightNextRegion = false,
                            showCompleteGlow = true
                        )
                    }

                    // Top-left floating stitched woolen button
                    Canvas(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .offset(x = (-18).dp, y = (-12).dp)
                            .size(44.dp)
                            .graphicsLayer {
                                translationY = buttonFloatY
                                rotationZ = buttonTilt
                            }
                            .testTag("victory_floating_button_left")
                    ) {
                        drawWoolenButton(
                            center = Offset(size.width / 2f, size.height / 2f),
                            radius = size.minDimension * 0.42f,
                            color = YarnColor.PINK.baseColor,
                            rimColor = YarnColor.PINK.shadowColor,
                            fourHoles = true
                        )
                    }

                    // Bottom-right floating woolen button
                    Canvas(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = 18.dp, y = 10.dp)
                            .size(40.dp)
                            .graphicsLayer {
                                translationY = -buttonFloatY
                                rotationZ = -buttonTilt * 1.1f
                            }
                            .testTag("victory_floating_button_right")
                    ) {
                        drawWoolenButton(
                            center = Offset(size.width / 2f, size.height / 2f),
                            radius = size.minDimension * 0.42f,
                            color = YarnColor.TEAL.baseColor,
                            rimColor = YarnColor.TEAL.shadowColor,
                            fourHoles = false
                        )
                    }
                }
            }

            // Rewards card
            AnimatedVisibility(
                visible = showRewards,
                enter = scaleIn() + fadeIn()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(CreamCard)
                        .border(2.dp, CreamCardBorder, RoundedCornerShape(20.dp))
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = when {
                            isDailyMode && dailyBonusBitsEarned > 0 -> stringResource(R.string.daily_bonus_saved, dailyBonusBitsEarned)
                            isDailyMode -> stringResource(R.string.daily_already_claimed)
                            else -> stringResource(R.string.victory_saved)
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = SuccessGreenDark,
                        textAlign = TextAlign.Center
                    )
                    if (isAllLevelsComplete) {
                        Text(
                            text = stringResource(R.string.victory_all_complete),
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkWarmBrown,
                            textAlign = TextAlign.Center
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(CreamCardBorder.copy(alpha = 0.25f))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            YarnBallIcon(sizeDp = 22.dp)
                            Text(
                                text = stringResource(R.string.victory_yarn_bits_reward, yarnBitsEarned),
                                style = MaterialTheme.typography.titleMedium,
                                color = InkCharcoal
                            )
                        }
                        CoinBadge(
                            coins = coinsEarned,
                            modifier = Modifier.testTag("victory_coins_reward")
                        )
                    }
                    if (comboBonusCoins > 0) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(GoldCoin.copy(alpha = 0.28f))
                                .border(1.2.dp, GoldCoinDark.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                                .testTag("victory_combo_bonus")
                        ) {
                            Text(
                                text = stringResource(R.string.combo_victory_bonus, comboBonusCoins),
                                style = MaterialTheme.typography.labelLarge,
                                color = InkCharcoal
                            )
                        }
                    }
                }
            }

            // Action buttons
            AnimatedVisibility(
                visible = showButtons,
                enter = fadeIn() + scaleIn()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CraftButton(
                            text = when {
                                isDailyMode -> stringResource(R.string.home_back)
                                isAllLevelsComplete -> stringResource(R.string.victory_replay)
                                else -> stringResource(R.string.victory_next_level)
                            },
                            onClick = onNextLevel,
                            containerColor = SuccessGreen,
                            shadowColor = SuccessGreenDark,
                            testTag = "victory_next_level_button",
                            leadingContent = {
                                Icon(
                                    imageVector = if (isAllLevelsComplete) Icons.Rounded.Refresh else Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = CreamCard
                                )
                            },
                            modifier = Modifier.weight(1.2f)
                        )

                        CraftButton(
                            text = if (bonusClaimed) {
                                stringResource(R.string.victory_bonus_claimed)
                            } else {
                                stringResource(R.string.victory_bonus_ad)
                            },
                            onClick = onClaimTripleBonus,
                            enabled = !bonusClaimed,
                            containerColor = CoralButton,
                            shadowColor = CoralButtonDark,
                            testTag = "victory_bonus_button",
                            leadingContent = if (!bonusClaimed) {
                                { CraftBadgePill(text = stringResource(R.string.victory_ad_tag)) }
                            } else null,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (!isAllLevelsComplete) {
                        CraftButton(
                            text = stringResource(R.string.victory_replay),
                            onClick = onReplay,
                            containerColor = CraftBluePrimary,
                            shadowColor = CraftBlueDark,
                            testTag = "victory_replay_button",
                            leadingContent = {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    tint = CreamCard
                                )
                            }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}
