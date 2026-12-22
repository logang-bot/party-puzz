package com.restrusher.partypuzl.ui.views.game.miniGames.hotPotato

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.restrusher.partypuzl.ui.theme.BlastCore
import com.restrusher.partypuzl.ui.theme.BlastEdge
import com.restrusher.partypuzl.ui.theme.HotPotatoBoomTone
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneBeat
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.common.cameraShake
import com.restrusher.partypuzl.ui.views.game.miniGames.common.fadeInWhen
import com.restrusher.partypuzl.ui.views.game.miniGames.common.keyframes
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberAmbientSeconds
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberSceneClock
import kotlin.math.pow

/** The one warning before the flash, too short to react to. */
internal const val SIZZLE_SECONDS = 0.3f

/** The flash is fully white from here, which hides the swap to the aftermath. */
private const val SWAP_AT = 0.35f
private const val SCENE_SECONDS = 3.6f
private const val CALM_FLASH_SECONDS = 0.15f

/** The potato sizzles, blows up in the holder's face, and the BOOM screen is what is left. */
@Composable
internal fun HotPotatoExplosion(
    turn: PotatoTurn,
    boom: BoomSummary,
    seconds: () -> Float,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
    clock: SceneClock = rememberSceneClock(SCENE_SECONDS)
) {
    val swapped by remember(clock) { derivedStateOf { clock.seconds >= SWAP_AT } }
    val aftermath = remember(clock) { clock.delayedBy(SIZZLE_SECONDS) }
    Box(modifier = modifier.fillMaxSize().background(HotPotatoBoomTone.background)) {
        Box(modifier = Modifier.fillMaxSize().cameraShake(clock, SceneBeat(SIZZLE_SECONDS, 0.8f))) {
            if (swapped) {
                HotPotatoBoomScreen(boom, aftermath, seconds, onContinue)
            } else {
                HotPotatoHoldScreen(turn, seconds, motion = HoldMotion(sizzle = clock))
            }
            PotatoStage {
                PotatoSpot {
                    WhiteHotGlow(clock)
                    ExplosionParticles(clock)
                }
            }
        }
        BlastFlash(clock)
    }
}

/** The reduce-motion boom: a short white flash, then the finished BOOM screen fades in. */
@Composable
internal fun HotPotatoCalmExplosion(turn: PotatoTurn, boom: BoomSummary, onContinue: () -> Unit, modifier: Modifier = Modifier) {
    val elapsed by rememberAmbientSeconds()
    val flashed by remember { derivedStateOf { elapsed >= CALM_FLASH_SECONDS } }
    Box(modifier = modifier.fillMaxSize()) {
        if (!flashed) HotPotatoHoldScreen(turn, { 0f })
        Box(Modifier.fillMaxSize().graphicsLayer { alpha = (elapsed / CALM_FLASH_SECONDS).coerceIn(0f, 1f) }.background(HotPotatoBoomTone.flash))
        if (flashed) {
            HotPotatoBoomScreen(boom, rememberSceneClock(SCENE_SECONDS, frozen = true), { 0f }, onContinue, Modifier.fadeInWhen(true))
        }
    }
}

@Composable
private fun WhiteHotGlow(clock: SceneClock) {
    Canvas(modifier = Modifier.requiredSize(900.dp)) {
        val p = clock.progress(0f, 0.32f).pow(2)
        val glow = Brush.radialGradient(0f to BlastCore, 0.5f to BlastEdge, 1f to Color.Transparent)
        drawCircle(glow, alpha = keyframes(p, 0f to 0f, 0.96f to 1f, 1f to 0f))
    }
}

@Composable
private fun BlastFlash(clock: SceneClock) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = keyframes(clock.progress(SIZZLE_SECONDS, 0.75f), 0f to 0f, 0.07f to 1f, 1f to 0f) }
            .background(HotPotatoBoomTone.flash)
    )
}

@Preview(name = "HotPotatoExplosion – Sizzle", showBackground = true, widthDp = 396, heightDp = 860)
@Composable
private fun HotPotatoExplosionPreview() {
    HotPotatoExplosion(previewTurn(PotatoLook.CALM), previewBoom, { 0f }, {}, clock = rememberSceneClock(0.2f, frozen = true))
}

@Preview(name = "HotPotatoExplosion – Dark, shockwave", showBackground = true, widthDp = 396, heightDp = 860, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HotPotatoExplosionDarkPreview() {
    HotPotatoExplosion(previewTurn(PotatoLook.CRITICAL), previewBoom, { 0f }, {}, clock = rememberSceneClock(0.75f, frozen = true))
}

@Preview(name = "HotPotatoCalmExplosion", showBackground = true, widthDp = 396, heightDp = 860)
@Composable
private fun HotPotatoCalmExplosionPreview() {
    HotPotatoCalmExplosion(previewTurn(PotatoLook.HOT), previewBoom, {})
}

@Preview(name = "HotPotatoCalmExplosion – Dark", showBackground = true, widthDp = 396, heightDp = 860, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HotPotatoCalmExplosionDarkPreview() {
    HotPotatoCalmExplosion(previewTurn(PotatoLook.CALM), previewBoom, {})
}
