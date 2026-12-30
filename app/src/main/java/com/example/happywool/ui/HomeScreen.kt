package com.example.happywool.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.happywool.ads.AdMobBannerView
import com.example.happywool.data.DailyPuzzleProvider
import com.example.happywool.model.GameState
import com.example.happywool.ui.components.CoinBadge
import com.example.happywool.ui.components.CraftButton
import com.example.happywool.ui.components.CraftIconSquareButton
import com.example.happywool.ui.components.CraftStripedBackground
import com.example.happywool.ui.components.YarnBitsInlineBadge
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamCardBorder
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.GoldCoinDark
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkWarmBrown
import com.example.ui.theme.SageGreen
import com.example.ui.theme.SageGreenDark
import com.example.ui.theme.SuccessGreenDark
import com.example.ui.theme.WoodShadow

@Composable
fun HomeScreen(
    state: GameState,
    totalLevels: Int,
    onPlayClick: () -> Unit,
    onPlayDaily: () -> Unit,
    onOpenLevels: () -> Unit,
    onOpenGallery: () -> Unit,
    onToggleSound: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val finishedCount = state.completedLevels.size
    val nextPlayLevel = state.highestUnlockedLevel.coerceIn(1, totalLevels)

    CraftStripedBackground(modifier = modifier.testTag("home_screen")) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 500.dp)
                .align(Alignment.Center)
                .padding(horizontal = 24.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar: Coins & Bits on left, quick audio/settings icons on right
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CoinBadge(coins = state.coins)
                    YarnBitsInlineBadge(bits = state.yarnBits, showLabel = true)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Compact saved badge pill
                    Box(
                        modifier = Modifier
                            .padding(end = 2.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(CreamCard)
                            .border(1.2.dp, CreamCardBorder, RoundedCornerShape(12.dp))
                            .padding(horizontal = 9.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.home_saved_short, finishedCount, totalLevels),
                            style = MaterialTheme.typography.labelSmall,
                            color = InkCharcoal
                        )
                    }
                    CraftIconSquareButton(
                        icon = if (state.settings.soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                        contentDescription = stringResource(R.string.hud_sfx_desc),
                        active = state.settings.soundEnabled,
                        onClick = onToggleSound,
                        testTag = "home_sound_toggle"
                    )
                    CraftIconSquareButton(
                        icon = Icons.Rounded.Settings,
                        contentDescription = stringResource(R.string.hud_settings_desc),
                        onClick = onOpenSettings,
                        testTag = "home_settings_button"
                    )
                }
            }

            // Center hero medallion & editorial serif title
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(176.dp)
                        .shadow(12.dp, RoundedCornerShape(32.dp), ambientColor = WoodShadow.copy(alpha = 0.38f))
                        .clip(RoundedCornerShape(32.dp))
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_happy_wool_art),
                        contentDescription = stringResource(R.string.app_name),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.displayLarge,
                    color = InkCharcoal,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = stringResource(R.string.home_subtitle, totalLevels),
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkWarmBrown,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.widthIn(max = 280.dp)
                )
                Text(
                    text = stringResource(R.string.home_finished_count, finishedCount, totalLevels),
                    style = MaterialTheme.typography.labelMedium,
                    color = InkMuted
                )
            }

            // Daily Knitted Puzzle Card + bottom action dock
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DailyPuzzleCard(
                    patternName = state.dailyPatternName.ifEmpty { "Daily Pattern" },
                    completedToday = state.dailyCompletedToday,
                    streak = state.dailyStreak,
                    resetMillis = state.dailyResetMillis,
                    onClick = onPlayDaily
                )
                CraftButton(
                    text = stringResource(R.string.home_play_level, nextPlayLevel),
                    onClick = onPlayClick,
                    containerColor = SageGreen,
                    shadowColor = SageGreenDark,
                    contentColor = CreamCard,
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = CreamCard,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "home_play_button"
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CraftButton(
                        text = stringResource(R.string.home_levels),
                        onClick = onOpenLevels,
                        containerColor = CreamCard,
                        shadowColor = CreamCardBorder,
                        contentColor = InkCharcoal,
                        leadingContent = {
                            Icon(
                                imageVector = Icons.Rounded.GridView,
                                contentDescription = null,
                                tint = InkWarmBrown,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "home_levels_button"
                    )
                    CraftButton(
                        text = stringResource(R.string.home_gallery),
                        onClick = onOpenGallery,
                        containerColor = CreamCard,
                        shadowColor = CreamCardBorder,
                        contentColor = InkCharcoal,
                        leadingContent = {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = SageGreen,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "home_gallery_button"
                    )
                }

                AdMobBannerView(modifier = Modifier.padding(top = 2.dp))
            }
        }
    }
}

@Composable
private fun DailyPuzzleCard(
    patternName: String,
    completedToday: Boolean,
    streak: Int,
    resetMillis: Long,
    onClick: () -> Unit
) {
    val totalSec = (resetMillis / 1000L).coerceAtLeast(0L)
    val hrs = totalSec / 3600L
    val mins = (totalSec % 3600L) / 60L
    val secs = totalSec % 60L
    val cardShape = RoundedCornerShape(18.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, cardShape, ambientColor = WoodShadow.copy(alpha = 0.25f))
            .clip(cardShape)
            .background(
                Brush.horizontalGradient(
                    colors = if (completedToday) {
                        listOf(CreamCard, Color(0xFFEDF3E9))
                    } else {
                        listOf(Color(0xFFFFF8E5), Color(0xFFFCEFC8))
                    }
                )
            )
            .border(
                width = 1.6.dp,
                color = if (completedToday) SageGreen.copy(alpha = 0.65f) else GoldCoinDark,
                shape = cardShape
            )
            .padding(horizontal = 14.dp, vertical = 11.dp)
            .testTag("home_daily_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (completedToday) Icons.Rounded.CheckCircle else Icons.Rounded.CalendarToday,
                        contentDescription = null,
                        tint = if (completedToday) SuccessGreenDark else GoldCoinDark,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = stringResource(if (completedToday) R.string.daily_claimed else R.string.daily_badge),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (completedToday) SuccessGreenDark else InkWarmBrown
                    )
                    if (streak > 0) {
                        Text(
                            text = "· " + stringResource(R.string.daily_streak_badge, streak),
                            style = MaterialTheme.typography.labelSmall,
                            color = SuccessGreenDark
                        )
                    }
                }
                Text(
                    text = patternName,
                    style = MaterialTheme.typography.titleMedium,
                    color = InkCharcoal,
                    maxLines = 1
                )
                Text(
                    text = stringResource(
                        R.string.daily_rewards_hint,
                        DailyPuzzleProvider.DAILY_COIN_REWARD,
                        DailyPuzzleProvider.DAILY_BONUS_YARN_BITS
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = InkWarmBrown,
                    maxLines = 1
                )
                Text(
                    text = stringResource(R.string.daily_reset_countdown, hrs, mins, secs),
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted,
                    maxLines = 1,
                    modifier = Modifier.testTag("home_daily_countdown")
                )
            }

            CraftButton(
                text = stringResource(if (completedToday) R.string.daily_replay else R.string.daily_play),
                onClick = onClick,
                containerColor = if (completedToday) SageGreen else GoldCoin,
                shadowColor = if (completedToday) SageGreenDark else GoldCoinDark,
                contentColor = if (completedToday) CreamCard else InkCharcoal,
                testTag = "home_daily_play_button"
            )
        }
    }
}

