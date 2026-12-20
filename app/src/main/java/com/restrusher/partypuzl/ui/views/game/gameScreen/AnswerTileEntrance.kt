package com.restrusher.partypuzl.ui.views.game.gameScreen

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.delay

private const val STAGGER_MS = 70L
private const val START_SCALE = 0.6f

/**
 * Fades and pops [content] in like a bubble, [order] steps after the first tile. One bouncy spring
 * drives both: it overshoots past full size before settling, which gives the pop, while the alpha
 * is clamped so it never reads past opaque. Changing [key] (a new question) replays it.
 */
@Composable
internal fun BubbleInTile(
    order: Int,
    key: Any,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val progress = remember(key) { Animatable(0f) }
    LaunchedEffect(key) {
        delay(order * STAGGER_MS)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }
    Box(
        modifier = modifier.graphicsLayer {
            val value = progress.value
            alpha = value.coerceIn(0f, 1f)
            scaleX = START_SCALE + (1f - START_SCALE) * value
            scaleY = scaleX
        }
    ) {
        content()
    }
}
