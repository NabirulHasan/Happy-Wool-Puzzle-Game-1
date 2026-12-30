package com.example.happywool.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.happywool.model.TutorialStep
import com.example.happywool.ui.components.CraftButton
import com.example.ui.theme.CraftBluePrimary
import com.example.ui.theme.CraftBlueDark
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamCardBorder
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.InkMuted
import com.example.ui.theme.OverlayScrim

/**
 * Interactive non-blocking tutorial bubbles for the first level.
 * Allows tapping the actual yarn shelf during step 2/3 so progression reacts to real actions!
 */
@Composable
fun TutorialOverlay(
    step: TutorialStep,
    onAdvance: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visible = step != TutorialStep.DONE
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        val message = when (step) {
            TutorialStep.TARGET_COLOR -> stringResource(R.string.tutorial_step_target)
            TutorialStep.MATCH_YARN -> stringResource(R.string.tutorial_step_match)
            TutorialStep.STORAGE_RAIL -> stringResource(R.string.tutorial_step_storage)
            TutorialStep.COMPLETE_PICTURE -> stringResource(R.string.tutorial_step_complete)
            TutorialStep.DONE -> ""
        }
        val pointsUp = (step == TutorialStep.TARGET_COLOR || step == TutorialStep.COMPLETE_PICTURE)
        val isModalScrim = (step == TutorialStep.TARGET_COLOR || step == TutorialStep.COMPLETE_PICTURE)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (isModalScrim) {
                        Modifier
                            .background(OverlayScrim.copy(alpha = 0.50f))
                            .clickable(onClick = onAdvance)
                    } else {
                        Modifier
                    }
                )
                .padding(horizontal = 24.dp)
                .testTag("tutorial_overlay")
        ) {
            val bubbleAlignment = when (step) {
                TutorialStep.TARGET_COLOR -> Alignment.Center
                TutorialStep.MATCH_YARN -> Alignment.TopCenter
                TutorialStep.STORAGE_RAIL -> Alignment.Center
                TutorialStep.COMPLETE_PICTURE -> Alignment.Center
                TutorialStep.DONE -> Alignment.Center
            }
            val topPad = if (step == TutorialStep.MATCH_YARN) 112.dp else 0.dp

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .align(bubbleAlignment)
                    .padding(top = topPad)
                    .fillMaxWidth()
            ) {
                if (pointsUp) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowUpward,
                        contentDescription = null,
                        tint = GoldCoin,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .shadow(10.dp, RoundedCornerShape(22.dp))
                        .clip(RoundedCornerShape(22.dp))
                        .background(CreamCard)
                        .border(2.5.dp, GoldCoin, RoundedCornerShape(22.dp))
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = message,
                            style = MaterialTheme.typography.titleMedium,
                            color = InkCharcoal,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("tutorial_message_text")
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            TextButton(
                                onClick = onSkip,
                                modifier = Modifier.testTag("tutorial_skip_button")
                            ) {
                                Text(
                                    text = stringResource(R.string.tutorial_skip),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = InkMuted
                                )
                            }
                            CraftButton(
                                text = stringResource(R.string.tutorial_got_it),
                                onClick = onAdvance,
                                containerColor = CraftBluePrimary,
                                shadowColor = CraftBlueDark,
                                testTag = "tutorial_next_button"
                            )
                        }
                    }
                }

                if (!pointsUp) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowDownward,
                        contentDescription = null,
                        tint = GoldCoin,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
        }
    }
}
