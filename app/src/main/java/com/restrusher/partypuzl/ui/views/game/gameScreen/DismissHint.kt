package com.restrusher.partypuzl.ui.views.game.gameScreen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.restrusher.partypuzl.ui.theme.Ink
import com.restrusher.partypuzl.ui.theme.ink

private const val GROW_MS = 300
private const val FADE_MS = 250

/**
 * The "Tap to dismiss" line for content that only offers it after the player acts. It grows its
 * own height in before fading in, so centred content above it glides up instead of jumping.
 */
@Composable
internal fun DismissHint(
    visible: Boolean,
    text: String,
    modifier: Modifier = Modifier,
    topSpacing: Dp = 12.dp
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = expandVertically(tween(GROW_MS), expandFrom = Alignment.Top) +
                fadeIn(tween(FADE_MS, delayMillis = GROW_MS / 2)),
        exit = fadeOut(tween(FADE_MS)) + shrinkVertically(tween(GROW_MS))
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(topSpacing))
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.ink(Ink.Tertiary),
                textAlign = TextAlign.Center
            )
        }
    }
}
