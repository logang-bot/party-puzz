package com.restrusher.partypuzl.ui.views.game.miniGames.common

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer

private const val SLIDE_MS = 500

private val SlideEasing = CubicBezierEasing(0.45f, 0f, 0.55f, 1f)

/** How a turn changes hands: in from the right and out to the left, tilting up to 6° on the way. */
@Composable
internal fun Modifier.slidingTurn(scope: AnimatedVisibilityScope): Modifier {
    val slide by scope.transition.animateFloat(transitionSpec = { tween(SLIDE_MS, easing = SlideEasing) }, label = "turnSlide") {
        when (it) {
            EnterExitState.PreEnter -> 1f
            EnterExitState.Visible -> 0f
            EnterExitState.PostExit -> -1f
        }
    }
    return graphicsLayer {
        translationX = slide * size.width
        rotationZ = slide * 6f
    }
}
