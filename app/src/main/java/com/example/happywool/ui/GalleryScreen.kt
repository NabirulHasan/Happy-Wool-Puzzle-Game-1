package com.example.happywool.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.happywool.ads.AdMobNativeAdView
import com.example.happywool.model.LevelData
import com.example.happywool.model.SavedArtwork
import com.example.happywool.rendering.SavedArtworkMiniCanvas
import com.example.happywool.ui.components.CraftStripedBackground
import com.example.happywool.ui.components.WoodFrameBox
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamCardBorder
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkWarmBrown
import com.example.ui.theme.SageGreen
import com.example.ui.theme.WoodShadow

@Composable
fun GalleryScreen(
    levels: List<LevelData>,
    savedArtworks: Map<Int, SavedArtwork>,
    highestUnlockedLevel: Int,
    onBackHome: () -> Unit,
    onSelectLevel: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val savedCount = savedArtworks.size
    val ranges = remember {
        listOf(
            1..20 to "1–20",
            21..40 to "21–40",
            41..60 to "41–60",
            61..80 to "61–80",
            81..100 to "81–100"
        )
    }
    var selectedRangeIndex by remember { mutableIntStateOf(0) }
    val activeRange = ranges[selectedRangeIndex].first
    val visibleLevels = remember(levels, activeRange) {
        levels.filter { it.id in activeRange }
    }

    CraftStripedBackground(modifier = modifier.testTag("gallery_screen")) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
                .padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top bar: ← Home | Gallery | X/100 saved
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(CreamCard)
                        .border(1.2.dp, CreamCardBorder, RoundedCornerShape(14.dp))
                        .clickable(onClick = onBackHome)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("gallery_home_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.hud_back_desc),
                        tint = InkCharcoal,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(R.string.home_back),
                        style = MaterialTheme.typography.labelMedium,
                        color = InkCharcoal
                    )
                }

                Text(
                    text = stringResource(R.string.gallery_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = InkCharcoal
                )

                Text(
                    text = stringResource(R.string.gallery_saved_count, savedCount, levels.size),
                    style = MaterialTheme.typography.labelMedium,
                    color = InkWarmBrown
                )
            }

            // 1–20 | 21–40 | 41–60 | 61–80 | 81–100 pagination pills matching Screenshot 1
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
            ) {
                ranges.forEachIndexed { idx, (_, label) ->
                    val selected = idx == selectedRangeIndex
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) SageGreen else CreamCard)
                            .border(
                                1.2.dp,
                                if (selected) SageGreen else CreamCardBorder,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedRangeIndex = idx }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("gallery_tab_$idx"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) CreamCard else InkWarmBrown
                        )
                    }
                }
            }

            Text(
                text = stringResource(R.string.gallery_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = InkWarmBrown,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 10.dp)
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(bottom = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                items(visibleLevels, key = { it.id }) { level ->
                    val saved = savedArtworks[level.id]
                    val isUnlocked = level.id <= highestUnlockedLevel
                    val cardShape = RoundedCornerShape(16.dp)

                    Column(
                        modifier = Modifier
                            .shadow(3.dp, cardShape, ambientColor = WoodShadow.copy(alpha = 0.2f))
                            .clip(cardShape)
                            .background(CreamCard)
                            .border(1.2.dp, CreamCardBorder, cardShape)
                            .clickable(enabled = isUnlocked) { onSelectLevel(level.id) }
                            .padding(10.dp)
                            .testTag("gallery_card_${level.id}"),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            WoodFrameBox(
                                cornerRadius = 12.dp,
                                frameThickness = 6.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1.12f)
                            ) {
                                SavedArtworkMiniCanvas(
                                    level = level,
                                    regionColors = saved?.regionColors ?: emptyMap(),
                                    mutedPreview = (saved == null)
                                )
                            }
                            if (saved == null) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    if (!isUnlocked) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lock,
                                            contentDescription = null,
                                            tint = InkWarmBrown,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Text(
                                        text = stringResource(R.string.gallery_level_lock_label, level.id),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = InkWarmBrown
                                    )
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = if (saved != null) level.name else stringResource(R.string.gallery_unfinished),
                                style = MaterialTheme.typography.titleMedium,
                                color = if (saved != null) InkCharcoal else InkWarmBrown,
                                maxLines = 1
                            )
                            Text(
                                text = if (saved != null) {
                                    "${saved.yarnBitsEarned} Bits · ${saved.coinsEarned} coins"
                                } else {
                                    stringResource(R.string.gallery_complete_to_frame)
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = InkMuted,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            AdMobNativeAdView()
        }
    }
}
