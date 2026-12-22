package com.restrusher.partypuzl.ui.views.game.miniGames.common

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.withContext

/**
 * Lays [content] out in a box at least [designHeight] tall, shrinking the whole thing evenly
 * when the screen is shorter, so nothing is pushed off the bottom. Give a [designWidth] to
 * shrink it for narrow screens too.
 */
@Composable
internal fun FitToHeight(
    designHeight: Dp,
    modifier: Modifier = Modifier,
    designWidth: Dp = 0.dp,
    content: @Composable BoxScope.() -> Unit
) {
    BoxWithConstraints(contentAlignment = Alignment.Center, modifier = modifier) {
        val scale = minOf(1f, maxHeight / designHeight, if (designWidth > 0.dp) maxWidth / designWidth else 1f)
        Box(
            content = content,
            modifier = Modifier
                .requiredSize(maxWidth / scale, maxHeight / scale)
                .graphicsLayer { scaleX = scale; scaleY = scale }
        )
    }
}

/** Fades the content in when [enabled], which is how a scene appears with reduce motion on. */
@Composable
internal fun Modifier.fadeInWhen(enabled: Boolean): Modifier {
    val alpha = remember { Animatable(if (enabled) 0f else 1f) }
    LaunchedEffect(enabled) {
        if (enabled) withContext(FullSpeedMotion) { alpha.animateTo(1f, tween(400)) }
    }
    return graphicsLayer { this.alpha = alpha.value }
}
