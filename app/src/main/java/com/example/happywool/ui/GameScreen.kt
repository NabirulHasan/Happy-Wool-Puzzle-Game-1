package com.example.happywool.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Shuffle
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.happywool.game.GameViewModel
import com.example.happywool.model.GamePhase
import com.example.happywool.model.GameState
import com.example.happywool.model.LevelData
import com.example.happywool.model.YarnItem
import com.example.happywool.rendering.AnimatedYarnBall
import com.example.happywool.rendering.KnittedArtworkCanvas
import com.example.happywool.rendering.MatchCelebrationParticlesOverlay
import com.example.happywool.rendering.ThreadAnimationOverlay
import com.example.happywool.rendering.drawKnittedHeart
import com.example.happywool.rendering.drawStarParticle
import com.example.happywool.ui.components.CoinBadge
import com.example.happywool.ui.components.CraftStripedBackground
import com.example.happywool.ui.components.HudBar
import com.example.happywool.ui.components.ShelfView
import com.example.happywool.ui.components.StorageRail
import com.example.happywool.ui.components.WoodFrameBox
import com.example.happywool.ui.components.YarnBitsInlineBadge
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamCardBorder
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.GoldCoinDark
import com.example.ui.theme.HeartRose
import com.example.ui.theme.HintPillBg
import com.example.ui.theme.HintPillBorder
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.InkWarmBrown
import kotlin.math.roundToInt

@Composable
fun GameScreen(
    state: GameState,
    levels: List<LevelData>,
    onYarnClick: (YarnItem) -> Unit,
    onBackHome: () -> Unit,
    onSelectLevel: (Int) -> Unit,
    onNextLevel: () -> Unit,
    onReplayLevel: () -> Unit,
    onReplayLevelById: (Int) -> Unit,
    onClaimTripleBonus: () -> Unit,
    onUseUndo: () -> Unit,
    onUseHint: () -> Unit,
    onUseShuffle: () -> Unit,
    onAdvanceTutorial: () -> Unit,
    onSkipTutorial: () -> Unit,
    onReplayTutorial: () -> Unit,
    onOpenSettings: () -> Unit,
    onCloseSettings: () -> Unit,
    onOpenGallery: () -> Unit,
    onCloseGallery: () -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleSpoolSound: (Boolean) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onStayInLevel: () -> Unit,
    onConfirmExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val level = state.currentLevel
    var canvasOrigin by remember { mutableStateOf(Offset.Zero) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var spoolAnchor by remember { mutableStateOf<Offset?>(null) }

    val animatedProgress by animateFloatAsState(
        targetValue = state.progressPercent.coerceIn(0f, 100f),
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "frame_progress"
    )
    val displayedPercent = animatedProgress.roundToInt().coerceIn(0, 100)
    val storageMatchColors = remember(state.storageItems) {
        state.storageItems.groupingBy { it.color }.eachCount().filterValues { it >= 2 }.keys
    }
    val frameAccentColors = remember(level?.id, state.shelfItems) {
        val activeColors = state.shelfItems.filter { !it.isRemoved && !it.isMystery }.map { it.color }.distinct()
        val first = activeColors.firstOrNull() ?: com.example.happywool.model.YarnColor.PINK
        val second = activeColors.drop(1).firstOrNull() ?: com.example.happywool.model.YarnColor.YELLOW
        first to second
    }

    CraftStripedBackground(
        scrimAlpha = 0.24f,
        modifier = modifier.testTag("game_screen")
    ) {
        if (level != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .widthIn(max = 520.dp)
                    .align(Alignment.Center)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 1. Minimal Top HUD matching Screenshot 2
                HudBar(
                    levelId = level.id,
                    levelName = level.name,
                    remainingSpools = state.remainingSpools,
                    settings = state.settings,
                    onBackHome = onBackHome,
                    onToggleSpoolSound = { onToggleSpoolSound(!state.settings.spoolClickSoundEnabled) },
                    onToggleMusic = { onToggleMusic(!state.settings.musicEnabled) },
                    onToggleSound = { onToggleSound(!state.settings.soundEnabled) },
                    onRestartLevel = onReplayLevel,
                    remainingSeconds = state.remainingSeconds
                )

                // 2. Spacious Center Oak-Framed Knitted Tapestry Canvas with bottom-right % label + cozy combo effects
                val canvasDesc = stringResource(R.string.canvas_content_desc, level.name)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    WoodFrameBox(
                        cornerRadius = 18.dp,
                        frameThickness = 11.dp,
                        glowing = state.phase == GamePhase.COMPLETED ||
                            state.phase == GamePhase.RESULT ||
                            state.comboStreak >= 2,
                        bottomRightLabel = stringResource(R.string.hud_progress_format, displayedPercent),
                        progressFraction = animatedProgress / 100f,
                        modifier = Modifier
                            .fillMaxWidth(0.90f)
                            .aspectRatio(1.22f)
                            .semantics { contentDescription = canvasDesc }
                            .onGloballyPositioned { coords ->
                                canvasOrigin = coords.positionInRoot()
                                canvasSize = coords.size
                            }
                            .testTag("artwork_canvas_frame")
                    ) {
                        KnittedArtworkCanvas(
                            level = level,
                            regionStates = state.regionStates,
                            highlightNextRegion = true,
                            showCompleteGlow = state.phase == GamePhase.COMPLETED || state.phase == GamePhase.RESULT
                        )
                    }

                    // Playful animated plush yarn balls tucked on the tapestry frame corners
                    AnimatedYarnBall(
                        color = frameAccentColors.first,
                        sizeDp = 30.dp,
                        phaseOffsetMs = 0,
                        bobAmplitudePx = 4.5f,
                        highlighted = state.comboStreak >= 2,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .offset(x = 6.dp, y = (-6).dp)
                    )
                    AnimatedYarnBall(
                        color = frameAccentColors.second,
                        sizeDp = 28.dp,
                        phaseOffsetMs = 520,
                        bobAmplitudePx = 4.5f,
                        highlighted = state.comboStreak >= 2,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = (-6).dp, y = (-4).dp)
                    )

                    // Floating cozy combo streak multiplier pill with depleting timer bar
                    androidx.compose.animation.AnimatedVisibility(
                        visible = state.comboStreak >= 2 &&
                            state.comboBannerText != null &&
                            state.phase != GamePhase.COMPLETED &&
                            state.phase != GamePhase.RESULT &&
                            state.phase != GamePhase.FAILED,
                        enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(),
                        exit = scaleOut(tween(200)) + fadeOut(tween(200)),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 4.dp)
                    ) {
                        state.comboBannerText?.let { bannerText ->
                            ComboStreakPill(
                                text = bannerText,
                                remainingFraction = state.comboRemainingFraction,
                                burstToken = state.comboBurstToken
                            )
                        }
                    }
                }

                // 3. Sleek Oak 6-Slot Dark-Walnut Holding Rail (also serves as thread launch anchor)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .onGloballyPositioned { coords ->
                            val pos = coords.positionInRoot()
                            spoolAnchor = Offset(
                                x = pos.x + coords.size.width / 2f,
                                y = pos.y + coords.size.height / 2f
                            )
                        }
                ) {
                    StorageRail(
                        storageItems = state.storageItems,
                        maxCapacity = state.maxStorageCapacity,
                        shakeToken = state.storageShakeToken
                    )
                }

                // 4. Stacked Wooden Spool Shelf with +N counts and live pair-match anticipation
                ShelfView(
                    shelfItems = state.shelfItems,
                    highlightedIds = state.highlightedYarnIds,
                    interactionEnabled = state.phase == GamePhase.PLAYING ||
                        state.phase == GamePhase.TUTORIAL ||
                        state.phase == GamePhase.FILLING_ARTWORK,
                    onYarnClick = onYarnClick,
                    levelKey = level.id,
                    storageMatchColors = storageMatchColors
                )

                // 5. Calm Bottom Utility Bar: Coins/Bits left | Undo / Hint / Shuffle right
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                        CoinBadge(coins = state.coins, modifier = Modifier.testTag("hud_coins_badge"))
                        YarnBitsInlineBadge(bits = state.yarnBits, modifier = Modifier.testTag("hud_yarn_bits_badge"))
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ToolCostPill(
                            icon = Icons.AutoMirrored.Rounded.Undo,
                            cost = GameViewModel.UNDO_COST,
                            label = stringResource(R.string.tool_undo),
                            onClick = onUseUndo,
                            containerColor = CreamCard,
                            borderColor = CreamCardBorder,
                            testTag = "tool_undo_button"
                        )
                        ToolCostPill(
                            icon = Icons.Rounded.Lightbulb,
                            cost = GameViewModel.HINT_COST,
                            label = stringResource(R.string.tool_hint),
                            onClick = onUseHint,
                            containerColor = HintPillBg,
                            borderColor = HintPillBorder,
                            testTag = "tool_hint_button"
                        )
                        ToolCostPill(
                            icon = Icons.Rounded.Shuffle,
                            cost = GameViewModel.SHUFFLE_COST,
                            label = stringResource(R.string.tool_shuffle),
                            onClick = onUseShuffle,
                            containerColor = CreamCard,
                            borderColor = CreamCardBorder,
                            testTag = "tool_shuffle_button"
                        )
                    }
                }
            }

            // Floating feedback pill
            AnimatedVisibility(
                visible = state.feedbackBanner != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = 80.dp)
            ) {
                state.feedbackBanner?.let { msg ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(HeartRose)
                            .border(1.5.dp, CreamCard, RoundedCornerShape(16.dp))
                            .padding(horizontal = 16.dp, vertical = 9.dp)
                            .testTag("feedback_banner")
                    ) {
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.labelLarge,
                            color = CreamCard
                        )
                    }
                }
            }

            // Floating knitted hearts, stitched woolen buttons, and golden sparkle bursts on matches & combos
            MatchCelebrationParticlesOverlay(
                matchBurst = state.lastMatchBurst,
                comboStreak = state.comboStreak,
                comboMultiplier = state.comboMultiplier,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("match_particles_overlay")
            )

            // Organic unwinding yarn thread animation
            ThreadAnimationOverlay(
                activeThread = state.activeThread,
                startPointProvider = { spoolAnchor },
                targetPointProvider = { thread ->
                    if (canvasSize.width > 0 && canvasSize.height > 0) {
                        Offset(
                            x = canvasOrigin.x + canvasSize.width * thread.targetNormalized.x,
                            y = canvasOrigin.y + canvasSize.height * thread.targetNormalized.y
                        )
                    } else null
                }
            )

            if (state.phase == GamePhase.TUTORIAL) {
                TutorialOverlay(
                    step = state.tutorialStep,
                    onAdvance = onAdvanceTutorial,
                    onSkip = onSkipTutorial
                )
            }

            if (state.phase == GamePhase.RESULT) {
                VictoryOverlay(
                    level = level,
                    regionStates = state.regionStates,
                    yarnBitsEarned = state.levelYarnBitsEarned,
                    coinsEarned = state.levelCoinsEarned,
                    bonusClaimed = state.bonusClaimedForRun,
                    isAllLevelsComplete = state.isAllLevelsComplete,
                    isDailyMode = state.isDailyMode,
                    dailyBonusBitsEarned = state.dailyBonusBitsEarned,
                    comboBonusCoins = state.comboBonusCoins,
                    onNextLevel = onNextLevel,
                    onClaimTripleBonus = onClaimTripleBonus,
                    onReplay = onReplayLevel
                )
            }

            if (state.phase == GamePhase.FAILED && state.failReason != null) {
                LevelFailedDialog(
                    reason = state.failReason,
                    canUndo = state.canUndo && state.coins >= GameViewModel.UNDO_COST,
                    undoCost = GameViewModel.UNDO_COST,
                    onResetGame = onReplayLevel,
                    onUndo = onUseUndo,
                    onGoHome = onBackHome
                )
            }
        }

        if (state.showSettingsDialog) {
            SettingsDialog(
                settings = state.settings,
                onToggleSound = onToggleSound,
                onToggleSpoolSound = onToggleSpoolSound,
                onToggleMusic = onToggleMusic,
                onToggleHaptics = onToggleHaptics,
                onReplayTutorial = onReplayTutorial,
                onOpenGallery = onOpenGallery,
                onDismiss = onCloseSettings
            )
        }

        if (state.showCollectionDialog) {
            CollectionDialog(
                levels = levels,
                savedArtworks = state.savedArtworks,
                onReplayLevel = onReplayLevelById,
                onDismiss = onCloseGallery
            )
        }

        if (state.showExitDialog) {
            ExitConfirmDialog(
                onStay = onStayInLevel,
                onExit = onConfirmExit
            )
        }
    }
}

@Composable
private fun ToolCostPill(
    icon: ImageVector,
    cost: Int,
    label: String,
    onClick: () -> Unit,
    containerColor: Color,
    borderColor: Color,
    testTag: String
) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(containerColor)
            .border(1.2.dp, borderColor, shape)
            .semantics { contentDescription = "$label, $cost coins" }
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 6.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = InkWarmBrown,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = cost.toString(),
            style = MaterialTheme.typography.labelMedium,
            color = InkCharcoal,
            maxLines = 1
        )
    }
}

@Composable
private fun ComboStreakPill(
    text: String,
    remainingFraction: Float,
    burstToken: Long
) {
    val popScale = remember { Animatable(1f) }
    LaunchedEffect(burstToken) {
        if (burstToken > 0L) {
            popScale.snapTo(1.22f)
            popScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }
    val barProgress by animateFloatAsState(
        targetValue = remainingFraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 90),
        label = "combo_bar"
    )
    val desc = stringResource(R.string.combo_banner_desc, text)

    Column(
        modifier = Modifier
            .graphicsLayer {
                scaleX = popScale.value
                scaleY = popScale.value
            }
            .shadow(8.dp, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(GoldCoin, Color(0xFFFFE070), GoldCoinDark.copy(alpha = 0.95f))
                )
            )
            .border(1.8.dp, CreamCard, RoundedCornerShape(18.dp))
            .semantics { contentDescription = desc }
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .testTag("combo_streak_pill"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Canvas(modifier = Modifier.size(16.dp)) {
                drawStarParticle(
                    center = Offset(size.width / 2f, size.height / 2f),
                    outerRadius = size.minDimension * 0.48f,
                    color = CreamCard,
                    outlineColor = Color(0xFFB37A14)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = InkCharcoal,
                maxLines = 1
            )
            Canvas(modifier = Modifier.size(16.dp)) {
                drawKnittedHeart(
                    center = Offset(size.width / 2f, size.height / 2f),
                    radius = size.minDimension * 0.44f,
                    color = HeartRose,
                    rimColor = Color(0xFFB5414A),
                    stitchColor = CreamCard
                )
            }
        }
        Box(
            modifier = Modifier
                .widthIn(min = 128.dp)
                .fillMaxWidth(0.45f)
                .height(4.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(InkCharcoal.copy(alpha = 0.18f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(barProgress)
                    .height(4.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(CreamCard)
            )
        }
    }
}
