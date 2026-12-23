package com.restrusher.partypuzl.ui.views.game.miniGames.colorClash

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.common.easeOut
import com.restrusher.partypuzl.ui.views.game.miniGames.common.keyframes
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberSceneClock

private const val POP_SECONDS = ColorClashViewModel.LATE_TAP_GRACE_MS / 1000f

/**
 * The dots of a round, popping in together. Touches are read by the half behind them, so [onTap]
 * is only for accessibility services.
 */
@Composable
internal fun ClashDots(dots: List<ClashDot>, animate: Boolean, onTap: (Offset) -> Unit, modifier: Modifier = Modifier) {
    val clock = rememberSceneClock(POP_SECONDS, frozen = !animate)
    Box(modifier.fillMaxSize()) {
        dots.forEach { dot ->
            val name = stringResource(dot.color.nameRes)
            ClashDotView(
                dot = dot,
                modifier = Modifier.centredAt(dot.centre).poppingIn(clock).semantics {
                    role = Role.Button
                    contentDescription = name
                    onClick {
                        onTap(dot.centre)
                        true
                    }
                }
            )
        }
    }
}

@Composable
internal fun ClashDotView(dot: ClashDot, modifier: Modifier = Modifier, glowing: Boolean = true) {
    Canvas(modifier.size((CLASH_DOT_RADIUS * 2f).dp)) {
        val radius = CLASH_DOT_RADIUS * density
        if (glowing) drawClashGlow(dot.color, center, radius)
        drawClashDot(dot.color, center, radius)
    }
}

/** Places something the size of a dot with its middle at [centre]. */
internal fun Modifier.centredAt(centre: Offset): Modifier =
    offset((centre.x - CLASH_DOT_RADIUS).dp, (centre.y - CLASH_DOT_RADIUS).dp)

private fun Modifier.poppingIn(clock: SceneClock): Modifier = graphicsLayer {
    val p = easeOut(clock.progress(0f, POP_SECONDS))
    val scale = keyframes(p, 0f to 0.2f, 0.7f to 1.1f, 1f to 1f)
    scaleX = scale
    scaleY = scale
    alpha = keyframes(p, 0f to 0f, 0.7f to 1f)
}

@Preview(name = "ClashDots", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 396, heightDp = 369)
@Composable
private fun ClashDotsPreview() {
    ClashDots(previewClashRound.dots.values.first(), animate = false, onTap = {})
}

@Preview(name = "ClashDots – Dark", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 396, heightDp = 369, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ClashDotsDarkPreview() {
    ClashDots(previewClashRound.dots.values.last(), animate = false, onTap = {})
}
