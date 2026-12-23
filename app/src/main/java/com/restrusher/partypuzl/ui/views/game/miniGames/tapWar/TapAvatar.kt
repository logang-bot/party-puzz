package com.restrusher.partypuzl.ui.views.game.miniGames.tapWar

import android.content.res.Configuration
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.restrusher.partypuzl.ui.theme.PlayerTint
import com.restrusher.partypuzl.ui.views.game.miniGames.common.CirclePlayerAvatar
import com.restrusher.partypuzl.ui.views.game.miniGames.common.Dimming
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.common.dimmed
import com.restrusher.partypuzl.ui.views.game.miniGames.common.duel.DuelSeat
import com.restrusher.partypuzl.ui.views.game.miniGames.common.easeOut
import com.restrusher.partypuzl.ui.views.game.miniGames.common.keyframes
import com.restrusher.partypuzl.ui.views.game.miniGames.common.loopPhase
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberAmbientSeconds
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberSceneClock

private val PhotoSize = 120.dp
private const val DASHED_TURN_SECONDS = 22f
private const val BUMP_SCALE = 1.09f
private const val BUMP_MS = 160
private const val ENDING_SECONDS = 0.45f
private val BeatenDimming = Dimming(saturation = 0.2f, brightness = 0.75f)

/** How a player is lit: their colours, and how brightly they glow, 0..1. */
@Immutable
internal data class TapLight(val tint: PlayerTint, val strength: Float)

/** A half's player. They jump at every tap; at the end the winner swells and the loser drops. */
@Composable
internal fun TapAvatar(side: TapSide, light: TapLight, fate: TapFate?, motion: TapMotion, modifier: Modifier = Modifier) {
    Box(modifier.size(PhotoSize).then(if (motion.animate) Modifier.meeting(fate, motion.ending) else Modifier)) {
        if (fate == null) DashedRing(light, turning = motion.animate)
        Box(Modifier.fillMaxSize().bumpedBy(side.taps, enabled = motion.animate && fate == null)) {
            Canvas(Modifier.fillMaxSize()) { drawColourRing(light) }
            CirclePlayerAvatar(side.player, PhotoSize, if (fate == TapFate.LOST) Modifier.dimmed(BeatenDimming) else Modifier)
        }
    }
}

private fun Modifier.meeting(fate: TapFate?, ending: SceneClock): Modifier = when (fate) {
    TapFate.WON -> swelling(ending)
    TapFate.LOST -> dropping(ending)
    null -> this
}

private fun Modifier.swelling(ending: SceneClock): Modifier = graphicsLayer {
    val scale = keyframes(easeOut(ending.progress(0f, ENDING_SECONDS)), 0f to 1f, 0.4f to 1.24f, 0.7f to 1.12f, 1f to 1.16f)
    scaleX = scale
    scaleY = scale
}

private fun Modifier.dropping(ending: SceneClock): Modifier = graphicsLayer {
    val p = easeOut(ending.progress(0f, ENDING_SECONDS))
    translationY = 16f * p * density
    rotationZ = -13f * p
    scaleX = 1f - 0.14f * p
    scaleY = 1f - 0.14f * p
}

@Composable
private fun DashedRing(light: TapLight, turning: Boolean) {
    val seconds = rememberAmbientSeconds(turning)
    Canvas(Modifier.fillMaxSize()) {
        rotate(loopPhase(seconds.value, DASHED_TURN_SECONDS) * 360f) { drawDashes(light) }
    }
}

private fun DrawScope.drawDashes(light: TapLight) {
    val dashes = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 6.dp.toPx()))
    val color = light.tint.primary.copy(alpha = if (light.strength >= 0.5f) 0.67f else 0.33f)
    drawCircle(color, 81.dp.toPx(), style = Stroke(2.dp.toPx(), pathEffect = dashes))
}

@Composable
private fun Modifier.bumpedBy(taps: Int, enabled: Boolean): Modifier {
    val scale = remember { Animatable(1f) }
    LaunchedEffect(taps, enabled) {
        scale.snapTo(if (enabled && taps > 0) BUMP_SCALE else 1f)
        scale.animateTo(1f, tween(BUMP_MS, easing = LinearOutSlowInEasing))
    }
    return graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
    }
}

private fun DrawScope.drawColourRing(light: TapLight) {
    val ring = 66.dp.toPx()
    val glow = ring + (12f + 50f * light.strength) * density
    val halo = Brush.radialGradient(ring / glow to light.tint.primary.copy(alpha = 0.4f), 1f to Color.Transparent, center = center, radius = glow)
    drawCircle(halo, glow)
    drawCircle(Brush.linearGradient(listOf(light.tint.primary, light.tint.secondary)), ring)
}

@Preview(name = "TapAvatar – ahead", showBackground = true, backgroundColor = 0xFF0B1F24)
@Composable
private fun TapAvatarPreview() {
    val light = TapLight(previewTapTints.getValue(DuelSeat.BOTTOM), strength = 0.9f)
    TapAvatar(previewTapState.side(DuelSeat.BOTTOM), light, null, TapMotion(rememberSceneClock(1f), animate = true), Modifier.padding(60.dp))
}

@Preview(name = "TapAvatar – Dark, beaten", showBackground = true, backgroundColor = 0xFF0B1F24, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TapAvatarDarkPreview() {
    val light = TapLight(previewTapTints.getValue(DuelSeat.TOP), strength = 0f)
    TapAvatar(previewTapState.side(DuelSeat.TOP), light, TapFate.LOST, TapMotion(rememberSceneClock(1f), animate = true), Modifier.padding(60.dp))
}
