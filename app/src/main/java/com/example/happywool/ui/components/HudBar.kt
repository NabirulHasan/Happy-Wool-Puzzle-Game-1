package com.example.happywool.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.HourglassEmpty
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.happywool.model.UserSettings
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.InkWarmBrown

/**
 * Minimal calm top HUD matching Screenshot 2:
 * [←] Level X · Y left / Serif Level Name    [Spool Click] [Music] [SFX] [Restart]
 */
@Composable
fun HudBar(
    levelId: Int,
    levelName: String,
    remainingSpools: Int,
    settings: UserSettings,
    onBackHome: () -> Unit,
    onToggleSpoolSound: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleSound: () -> Unit,
    onRestartLevel: () -> Unit,
    remainingSeconds: Int = 0,
    modifier: Modifier = Modifier
) {
    val timerColor = when {
        remainingSeconds in 1..9 -> androidx.compose.ui.graphics.Color(0xFFC2414B)
        remainingSeconds in 10..20 -> androidx.compose.ui.graphics.Color(0xFFB7791F)
        else -> InkWarmBrown
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("game_top_hud"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.weight(1f)
        ) {
            CraftIconSquareButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.hud_back_desc),
                onClick = onBackHome,
                testTag = "hud_back_button"
            )
            Column(
                verticalArrangement = Arrangement.spacedBy(0.dp),
                modifier = Modifier.testTag("hud_level_label")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.hud_level_meta, levelId, remainingSpools),
                        style = MaterialTheme.typography.labelSmall,
                        color = InkWarmBrown,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (remainingSeconds > 0) {
                        val mins = remainingSeconds / 60
                        val secs = remainingSeconds % 60
                        Text(
                            text = stringResource(R.string.hud_timer_format, mins, secs),
                            style = MaterialTheme.typography.labelSmall,
                            color = timerColor,
                            maxLines = 1,
                            modifier = Modifier.testTag("hud_timer_text")
                        )
                    }
                }
                Text(
                    text = levelName,
                    style = MaterialTheme.typography.titleMedium,
                    color = InkCharcoal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // 4 compact craft audio & utility buttons matching Screenshot 2
        Row(verticalAlignment = Alignment.CenterVertically) {
            CraftIconSquareButton(
                icon = if (settings.spoolClickSoundEnabled) Icons.Rounded.HourglassEmpty else Icons.Rounded.TouchApp,
                contentDescription = stringResource(R.string.hud_spool_sound_desc),
                active = settings.spoolClickSoundEnabled,
                onClick = onToggleSpoolSound,
                testTag = "hud_spool_sound_toggle"
            )
            CraftIconSquareButton(
                icon = if (settings.musicEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                contentDescription = stringResource(R.string.hud_music_desc),
                active = settings.musicEnabled,
                onClick = onToggleMusic,
                testTag = "hud_music_toggle"
            )
            CraftIconSquareButton(
                icon = if (settings.soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                contentDescription = stringResource(R.string.hud_sfx_desc),
                active = settings.soundEnabled,
                onClick = onToggleSound,
                testTag = "hud_sfx_toggle"
            )
            CraftIconSquareButton(
                icon = Icons.Rounded.Refresh,
                contentDescription = stringResource(R.string.hud_restart_desc),
                onClick = onRestartLevel,
                testTag = "hud_restart_button"
            )
        }
    }
}
