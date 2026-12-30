package com.example.happywool.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.happywool.model.YarnColor
import com.example.happywool.rendering.YarnSpoolVisual
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamCardBorder
import com.example.ui.theme.InkWarmBrown
import com.example.ui.theme.WoodDark
import com.example.ui.theme.WoodHighlight
import com.example.ui.theme.WoodPrimary
import com.example.ui.theme.WoodShadow

@Composable
fun WorkRail(
    activeColor: YarnColor?,
    spinToken: Long,
    onSpoolAnchorChanged: (Offset) -> Unit,
    modifier: Modifier = Modifier
) {
    val spinAnim = remember { Animatable(0f) }
    LaunchedEffect(spinToken) {
        if (spinToken > 0L) {
            spinAnim.snapTo(0f)
            spinAnim.animateTo(
                targetValue = 360f,
                animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing)
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp),
        contentAlignment = Alignment.Center
    ) {
        // Long wooden working rod
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(16.dp)
                .shadow(4.dp, RoundedCornerShape(8.dp))
                .clip(RoundedCornerShape(8.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(WoodHighlight, WoodPrimary, WoodDark)
                    )
                )
                .border(1.dp, WoodShadow.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
        )

        // Left & right carved wooden pegs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            WoodenEndCap()
            WoodenEndCap()
        }

        // Center active spool cradle
        Box(
            modifier = Modifier
                .onGloballyPositioned { coords ->
                    val pos = coords.positionInRoot()
                    onSpoolAnchorChanged(
                        Offset(
                            x = pos.x + coords.size.width / 2f,
                            y = pos.y + coords.size.height / 2f
                        )
                    )
                }
                .size(54.dp)
                .clip(CircleShape)
                .background(CreamCard.copy(alpha = 0.92f))
                .border(2.dp, WoodDark, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (activeColor != null) {
                YarnSpoolVisual(
                    color = activeColor,
                    sizeDp = 42.dp,
                    rotationDeg = spinAnim.value,
                    highlighted = spinToken > 0L && spinAnim.value < 355f
                )
            } else {
                Text(
                    text = "•",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkWarmBrown.copy(alpha = 0.4f)
                )
            }
        }

        // Small subtle pill label on left
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 18.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(CreamCard)
                .border(1.dp, CreamCardBorder, RoundedCornerShape(10.dp))
                .padding(horizontal = 8.dp, vertical = 2.dp)
        ) {
            Text(
                text = stringResource(R.string.work_rail_label),
                style = MaterialTheme.typography.labelSmall,
                color = InkWarmBrown,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun WoodenEndCap() {
    Box(
        modifier = Modifier
            .size(width = 14.dp, height = 26.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(WoodDark, WoodHighlight, WoodShadow)
                )
            )
            .border(1.dp, WoodShadow, RoundedCornerShape(6.dp))
    )
}
