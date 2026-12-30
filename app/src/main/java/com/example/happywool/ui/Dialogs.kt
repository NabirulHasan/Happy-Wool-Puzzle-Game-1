package com.example.happywool.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.HourglassEmpty
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.happywool.model.LevelData
import com.example.happywool.model.SavedArtwork
import com.example.happywool.model.UserSettings
import com.example.happywool.rendering.SavedArtworkMiniCanvas
import com.example.happywool.ui.components.CoinBadge
import com.example.happywool.ui.components.CraftButton
import com.example.happywool.ui.components.WoodFrameBox
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamCardBorder
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.GoldCoinDark
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkWarmBrown
import com.example.ui.theme.SageGreen
import com.example.ui.theme.SageGreenDark
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenDark

@Composable
fun SettingsDialog(
    settings: UserSettings,
    onToggleSound: (Boolean) -> Unit,
    onToggleSpoolSound: (Boolean) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onReplayTutorial: () -> Unit,
    onOpenGallery: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(CreamCard)
                .border(1.5.dp, CreamCardBorder, RoundedCornerShape(22.dp))
                .padding(18.dp)
                .testTag("settings_dialog"),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineMedium,
                color = InkCharcoal
            )

            // Dedicated Audio Settings card with independent toggles
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CreamCardBorder.copy(alpha = 0.25f))
                    .border(1.2.dp, CreamCardBorder, RoundedCornerShape(16.dp))
                    .padding(12.dp)
                    .testTag("settings_audio_section"),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.settings_audio_section),
                    style = MaterialTheme.typography.labelLarge,
                    color = InkWarmBrown
                )

                AudioToggleRow(
                    title = stringResource(R.string.settings_sound),
                    subtitle = stringResource(
                        if (settings.soundEnabled) R.string.settings_sound_on else R.string.settings_sound_off
                    ),
                    icon = if (settings.soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                    checked = settings.soundEnabled,
                    onCheckedChange = onToggleSound,
                    rowTag = "settings_audio_toggle_row",
                    switchTag = "settings_sound_switch"
                )

                AudioToggleRow(
                    title = stringResource(R.string.settings_spool_sound),
                    subtitle = stringResource(
                        if (settings.spoolClickSoundEnabled) R.string.settings_spool_sound_on else R.string.settings_spool_sound_off
                    ),
                    icon = if (settings.spoolClickSoundEnabled) Icons.Rounded.HourglassEmpty else Icons.Rounded.TouchApp,
                    checked = settings.spoolClickSoundEnabled,
                    onCheckedChange = onToggleSpoolSound,
                    rowTag = "settings_spool_audio_row",
                    switchTag = "settings_spool_sound_switch"
                )

                AudioToggleRow(
                    title = stringResource(R.string.settings_music),
                    subtitle = stringResource(
                        if (settings.musicEnabled) R.string.settings_music_on else R.string.settings_music_off
                    ),
                    icon = if (settings.musicEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                    checked = settings.musicEnabled,
                    onCheckedChange = onToggleMusic,
                    rowTag = "settings_music_row",
                    switchTag = "settings_music_switch"
                )
            }

            // Haptics row
            AudioToggleRow(
                title = stringResource(R.string.settings_haptics),
                subtitle = null,
                icon = Icons.Rounded.Vibration,
                checked = settings.hapticsEnabled,
                onCheckedChange = onToggleHaptics,
                rowTag = "settings_haptics_row",
                switchTag = "settings_haptics_switch"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CraftButton(
                    text = stringResource(R.string.settings_replay_tutorial),
                    onClick = onReplayTutorial,
                    containerColor = CreamCard,
                    shadowColor = CreamCardBorder,
                    contentColor = InkCharcoal,
                    leadingContent = {
                        Icon(Icons.Rounded.HelpOutline, contentDescription = null, tint = InkWarmBrown, modifier = Modifier.size(18.dp))
                    },
                    modifier = Modifier.weight(1f),
                    testTag = "settings_replay_tutorial_button"
                )
                CraftButton(
                    text = stringResource(R.string.home_gallery),
                    onClick = {
                        onDismiss()
                        onOpenGallery()
                    },
                    containerColor = CreamCard,
                    shadowColor = CreamCardBorder,
                    contentColor = InkCharcoal,
                    leadingContent = {
                        Icon(Icons.Rounded.Collections, contentDescription = null, tint = SageGreen, modifier = Modifier.size(18.dp))
                    },
                    modifier = Modifier.weight(1f),
                    testTag = "settings_gallery_button"
                )
            }

            CraftButton(
                text = stringResource(R.string.settings_close),
                onClick = onDismiss,
                containerColor = SageGreen,
                shadowColor = SageGreenDark,
                modifier = Modifier.fillMaxWidth(),
                testTag = "settings_close_button"
            )
        }
    }
}

@Composable
private fun AudioToggleRow(
    title: String,
    subtitle: String?,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    rowTag: String,
    switchTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(CreamCard)
            .border(1.dp, CreamCardBorder, RoundedCornerShape(14.dp))
            .semantics { contentDescription = title }
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onCheckedChange
            )
            .padding(horizontal = 10.dp, vertical = 7.dp)
            .testTag(rowTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(
                        if (checked) SuccessGreen.copy(alpha = 0.16f)
                        else CreamCardBorder.copy(alpha = 0.35f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (checked) SuccessGreenDark else InkMuted,
                    modifier = Modifier.size(19.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = InkCharcoal
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (checked) SuccessGreenDark else InkMuted
                    )
                }
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(
                checkedTrackColor = SageGreen,
                checkedThumbColor = CreamCard,
                uncheckedTrackColor = CreamCardBorder.copy(alpha = 0.55f),
                uncheckedThumbColor = CreamCard,
                uncheckedBorderColor = InkMuted.copy(alpha = 0.4f)
            ),
            modifier = Modifier.testTag(switchTag)
        )
    }
}

@Composable
fun LevelsDialog(
    levels: List<LevelData>,
    highestUnlockedLevel: Int,
    completedLevels: Set<Int>,
    onSelectLevel: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val ranges = remember {
        listOf(
            1..20 to "1–20",
            21..40 to "21–40",
            41..60 to "41–60",
            61..80 to "61–80",
            81..100 to "81–100"
        )
    }
    var selectedRangeIdx by remember { mutableIntStateOf(((highestUnlockedLevel - 1) / 20).coerceIn(0, 4)) }
    val filteredLevels = remember(levels, selectedRangeIdx) {
        val r = ranges[selectedRangeIdx].first
        levels.filter { it.id in r }
    }
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(CreamCard)
                .border(1.5.dp, CreamCardBorder, RoundedCornerShape(22.dp))
                .padding(18.dp)
                .testTag("levels_dialog"),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.levels_panel_title),
                style = MaterialTheme.typography.headlineMedium,
                color = InkCharcoal
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
            ) {
                ranges.forEachIndexed { idx, (_, label) ->
                    val selected = idx == selectedRangeIdx
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) SageGreen else CreamCardBorder.copy(alpha = 0.25f))
                            .clickable { selectedRangeIdx = idx }
                            .padding(horizontal = 10.dp, vertical = 5.dp),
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
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .weight(1f, fill = false)
                    .fillMaxWidth()
            ) {
                items(filteredLevels, key = { it.id }) { level ->
                    val unlocked = level.id <= highestUnlockedLevel
                    val completed = level.id in completedLevels
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (unlocked) CreamCardBorder.copy(alpha = 0.22f) else CreamCardBorder.copy(alpha = 0.12f))
                            .border(
                                1.2.dp,
                                if (completed) SageGreen else CreamCardBorder,
                                RoundedCornerShape(14.dp)
                            )
                            .clickable(enabled = unlocked) { onSelectLevel(level.id) }
                            .padding(horizontal = 10.dp, vertical = 12.dp)
                            .testTag("level_dialog_card_${level.id}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Lv ${level.id}",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkMuted
                            )
                            Text(
                                text = level.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (unlocked) InkCharcoal else InkMuted,
                                maxLines = 1
                            )
                        }
                        if (!unlocked) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = GoldCoinDark, modifier = Modifier.size(18.dp))
                        } else if (completed) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SageGreen, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
            CraftButton(
                text = stringResource(R.string.settings_close),
                onClick = onDismiss,
                containerColor = SageGreen,
                shadowColor = SageGreenDark,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun CollectionDialog(
    levels: List<LevelData>,
    savedArtworks: Map<Int, SavedArtwork>,
    onReplayLevel: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(CreamCard)
                .border(1.5.dp, CreamCardBorder, RoundedCornerShape(22.dp))
                .padding(18.dp)
                .testTag("collection_dialog"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.gallery_title),
                style = MaterialTheme.typography.headlineMedium,
                color = InkCharcoal
            )

            if (savedArtworks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.gallery_empty),
                        style = MaterialTheme.typography.bodyLarge,
                        color = InkWarmBrown,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                val savedList = levels.filter { it.id in savedArtworks.keys }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth()
                ) {
                    items(savedList, key = { it.id }) { level ->
                        val art = savedArtworks[level.id]!!
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(CreamCardBorder.copy(alpha = 0.22f))
                                .border(1.dp, CreamCardBorder, RoundedCornerShape(14.dp))
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            WoodFrameBox(
                                cornerRadius = 10.dp,
                                frameThickness = 5.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                            ) {
                                SavedArtworkMiniCanvas(level = level, regionColors = art.regionColors)
                            }
                            Text(
                                text = level.name,
                                style = MaterialTheme.typography.labelLarge,
                                color = InkCharcoal,
                                maxLines = 1
                            )
                            CoinBadge(coins = art.coinsEarned)
                            CraftButton(
                                text = stringResource(R.string.gallery_replay),
                                onClick = { onReplayLevel(level.id) },
                                containerColor = SageGreen,
                                shadowColor = SageGreenDark,
                                leadingContent = {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, tint = CreamCard, modifier = Modifier.size(16.dp))
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            CraftButton(
                text = stringResource(R.string.gallery_close),
                onClick = onDismiss,
                containerColor = SageGreen,
                shadowColor = SageGreenDark,
                modifier = Modifier.fillMaxWidth(),
                testTag = "collection_close_button"
            )
        }
    }
}

@Composable
fun ExitConfirmDialog(
    onStay: () -> Unit,
    onExit: () -> Unit
) {
    Dialog(onDismissRequest = onStay) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(CreamCard)
                .border(1.5.dp, CreamCardBorder, RoundedCornerShape(22.dp))
                .padding(20.dp)
                .testTag("exit_dialog"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.exit_dialog_title),
                style = MaterialTheme.typography.headlineMedium,
                color = InkCharcoal,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.exit_dialog_body),
                style = MaterialTheme.typography.bodyMedium,
                color = InkWarmBrown,
                textAlign = TextAlign.Center
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CraftButton(
                    text = stringResource(R.string.exit_dialog_stay),
                    onClick = onStay,
                    containerColor = SageGreen,
                    shadowColor = SageGreenDark,
                    modifier = Modifier.weight(1f),
                    testTag = "exit_stay_button"
                )
                CraftButton(
                    text = stringResource(R.string.exit_dialog_exit),
                    onClick = onExit,
                    containerColor = CreamCard,
                    shadowColor = CreamCardBorder,
                    contentColor = InkCharcoal,
                    modifier = Modifier.weight(1f),
                    testTag = "exit_confirm_button"
                )
            }
        }
    }
}

@Composable
fun LevelFailedDialog(
    reason: com.example.happywool.model.FailReason,
    canUndo: Boolean,
    undoCost: Int,
    onResetGame: () -> Unit,
    onUndo: () -> Unit,
    onGoHome: () -> Unit
) {
    val isSlots = reason == com.example.happywool.model.FailReason.OUT_OF_SLOTS
    Dialog(onDismissRequest = {}) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(CreamCard)
                .border(1.5.dp, CreamCardBorder, RoundedCornerShape(22.dp))
                .padding(20.dp)
                .testTag("level_failed_dialog"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(if (isSlots) R.string.fail_title_slots else R.string.fail_title_time),
                style = MaterialTheme.typography.headlineMedium,
                color = InkCharcoal,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(if (isSlots) R.string.fail_body_slots else R.string.fail_body_time),
                style = MaterialTheme.typography.bodyMedium,
                color = InkWarmBrown,
                textAlign = TextAlign.Center
            )
            CraftButton(
                text = stringResource(R.string.fail_reset_button),
                onClick = onResetGame,
                containerColor = SageGreen,
                shadowColor = SageGreenDark,
                leadingContent = {
                    Icon(
                        Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = CreamCard,
                        modifier = Modifier.size(18.dp)
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "fail_reset_button"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (isSlots && canUndo) {
                    CraftButton(
                        text = stringResource(R.string.fail_undo_button, undoCost),
                        onClick = onUndo,
                        containerColor = GoldCoin,
                        shadowColor = GoldCoinDark,
                        contentColor = InkCharcoal,
                        modifier = Modifier.weight(1f),
                        testTag = "fail_undo_button"
                    )
                }
                CraftButton(
                    text = stringResource(R.string.fail_home_button),
                    onClick = onGoHome,
                    containerColor = CreamCard,
                    shadowColor = CreamCardBorder,
                    contentColor = InkCharcoal,
                    modifier = Modifier.weight(1f),
                    testTag = "fail_home_button"
                )
            }
        }
    }
}

