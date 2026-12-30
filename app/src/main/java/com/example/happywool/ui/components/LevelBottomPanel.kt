package com.example.happywool.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.happywool.model.LevelData
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamCardBorder
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.GoldCoinDark
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.InkMuted
import com.example.ui.theme.SuccessGreen

@Composable
fun LevelBottomPanel(
    levels: List<LevelData>,
    currentLevelId: Int,
    highestUnlockedLevel: Int,
    completedLevels: Set<Int>,
    onLevelSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    LaunchedEffect(currentLevelId) {
        val idx = levels.indexOfFirst { it.id == currentLevelId }
        if (idx >= 0) {
            listState.animateScrollToItem((idx - 1).coerceAtLeast(0))
        }
    }

    StitchedBluePanel(
        cornerRadius = 20.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("bottom_level_panel")
    ) {
        LazyRow(
            state = listState,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(levels, key = { it.id }) { level ->
                val isUnlocked = level.id <= highestUnlockedLevel
                val isCompleted = level.id in completedLevels
                val isCurrent = level.id == currentLevelId
                val cardShape = RoundedCornerShape(14.dp)

                val desc = if (isUnlocked) {
                    stringResource(R.string.level_card_unlocked_desc, level.id, level.name)
                } else {
                    stringResource(R.string.level_card_locked_desc, level.id)
                }

                Box(
                    modifier = Modifier
                        .width(68.dp)
                        .clip(cardShape)
                        .background(if (isUnlocked) CreamCard else CreamCard.copy(alpha = 0.72f))
                        .border(
                            width = if (isCurrent) 2.5.dp else 1.5.dp,
                            color = when {
                                isCurrent -> GoldCoin
                                isCompleted -> SuccessGreen
                                else -> CreamCardBorder
                            },
                            shape = cardShape
                        )
                        .semantics { contentDescription = desc }
                        .clickable(enabled = isUnlocked) { onLevelSelected(level.id) }
                        .padding(vertical = 6.dp, horizontal = 4.dp)
                        .testTag("level_card_${level.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.hud_level_format, level.id),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isUnlocked) InkCharcoal else InkMuted,
                                maxLines = 1
                            )
                        }
                        if (!isUnlocked) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(GoldCoin.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = GoldCoinDark,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        } else if (isCompleted) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = SuccessGreen,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Text(
                                text = level.name.take(7),
                                style = MaterialTheme.typography.labelSmall,
                                color = InkMuted,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
