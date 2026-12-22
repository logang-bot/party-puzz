package com.restrusher.partypuzl.ui.views.game.miniGames.hotPotato

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.ui.theme.displayFontFamily
import com.restrusher.partypuzl.ui.views.game.miniGames.common.BottomNextCard
import com.restrusher.partypuzl.ui.views.game.miniGames.common.GlowPill
import com.restrusher.partypuzl.ui.views.game.miniGames.common.MiniGameScene
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneChip
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneChipValue
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneHud
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SpinningRingAvatar
import com.restrusher.partypuzl.ui.views.game.miniGames.common.keyframes
import com.restrusher.partypuzl.ui.views.game.miniGames.common.loopPhase
import com.restrusher.partypuzl.ui.views.game.miniGames.results.nameSize
import com.restrusher.partypuzl.ui.views.game.miniGames.results.wobble
import kotlin.math.pow

private const val COUNTER_POP_SECONDS = 0.11f

/**
 * What is happening to the hold besides being held. [showPotato] is off while the potato is in
 * the air. [landing] runs the catch: the photo bounces and the counter pops. [sizzle] runs the
 * last moment before the explosion.
 */
@Immutable
internal data class HoldMotion(val showPotato: Boolean = true, val landing: SceneClock? = null, val sizzle: SceneClock? = null)

/** Whoever has the potato, in their own colour, and who gets it next. */
@Composable
internal fun HotPotatoHoldScreen(
    turn: PotatoTurn,
    seconds: () -> Float,
    modifier: Modifier = Modifier,
    motion: HoldMotion = HoldMotion()
) {
    MiniGameScene(wash = turn.tint.primary, modifier = modifier) {
        HeatAtmosphere(turn.heat, seconds)
        PotatoStage {
            PotatoHud(turn.passes, motion.landing)
            Box(modifier = Modifier.fillMaxSize().shaking(shakeAmplitude(turn.heat, motion), seconds)) {
                HolderPortrait(turn, seconds, motion, Modifier.align(Alignment.TopCenter).offset(y = 220.dp))
                if (motion.showPotato) HeldPotato(turn.heat, seconds, motion.sizzle)
                HolderName(turn, Modifier.align(Alignment.TopCenter).offset(y = 474.dp))
                GlowPill(
                    text = stringResource(R.string.hot_potato_has_potato),
                    iconRes = R.drawable.ic_deal_dare_flame,
                    color = turn.tint.primary,
                    modifier = Modifier.align(Alignment.TopCenter).offset(y = 554.dp)
                )
            }
            DoubleTapHint(seconds, Modifier.align(Alignment.TopCenter).offset(y = 608.dp))
            turn.next?.let {
                BottomNextCard(it, turn.then, Modifier.align(Alignment.BottomCenter).padding(start = 16.dp, end = 16.dp, bottom = 20.dp))
            }
        }
    }
}

@Composable
private fun PotatoHud(passes: Int, landing: SceneClock?, modifier: Modifier = Modifier) {
    SceneHud(modifier, Arrangement.End) {
        SceneChip(
            label = stringResource(R.string.hot_potato_passes),
            trailing = { SceneChipValue(passes.toString(), Modifier.counterPop(landing)) }
        )
    }
}

@Composable
private fun HolderPortrait(turn: PotatoTurn, seconds: () -> Float, motion: HoldMotion, modifier: Modifier = Modifier) {
    SpinningRingAvatar(
        player = turn.holder,
        tint = turn.tint,
        seconds = seconds,
        turnSeconds = 6f - turn.heat * 4f,
        photoModifier = Modifier.catchBounce(motion.landing),
        modifier = modifier
    )
}

@Composable
private fun BoxScope.HeldPotato(heat: Float, seconds: () -> Float, sizzle: SceneClock?) {
    val period = if (sizzle != null) 0.16f else 1.7f - heat * 1.15f
    PotatoSpot(Modifier.swelling(sizzle)) {
        HotPotatoArt(PotatoCondition(heat, sizzling = sizzle != null), seconds, Modifier.wobble(period, seconds))
    }
}

@Composable
private fun HolderName(turn: PotatoTurn, modifier: Modifier = Modifier) {
    val name = turn.holder.nickName
    Text(
        text = name,
        style = TextStyle(
            fontFamily = displayFontFamily,
            fontSize = if (name.length <= 8) 62.sp else nameSize(name),
            color = Color.White,
            textAlign = TextAlign.Center,
            shadow = Shadow(turn.tint.primary, blurRadius = 56f),
        ),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier.padding(horizontal = 12.dp)
    )
}

/** How hard the holder shakes, in dp: not at all while calm, up to 6 when critical, 8 in the sizzle. */
private fun shakeAmplitude(heat: Float, motion: HoldMotion): Float = when {
    motion.sizzle != null -> 8f
    heat < 0.55f -> 0f
    else -> (heat - 0.5f) * 13f
}

/** The design's `hp-shake`: a 0.09 s jitter of up to [amplitude] dp and 0.6°. */
private fun Modifier.shaking(amplitude: Float, seconds: () -> Float): Modifier {
    if (amplitude == 0f) return this
    return graphicsLayer {
        val p = loopPhase(seconds(), 0.09f)
        translationX = keyframes(p, 0f to -1f, 0.25f to 1f, 0.5f to -0.6f, 0.75f to 0.8f, 1f to -1f) * amplitude * density
        translationY = keyframes(p, 0f to 0f, 0.25f to 0.6f, 0.5f to -0.8f, 0.75f to -0.4f, 1f to 0f) * amplitude * density
        rotationZ = keyframes(p, 0f to -0.6f, 0.25f to 0.5f, 0.5f to -0.4f, 0.75f to 0.6f, 1f to -0.6f)
    }
}

private fun Modifier.counterPop(landing: SceneClock?): Modifier {
    if (landing == null) return this
    return graphicsLayer {
        val scale = keyframes(landing.progress(0.488f, COUNTER_POP_SECONDS), 0f to 1f, 0.3f to 1.9f, 1f to 1f)
        scaleX = scale
        scaleY = scale
    }
}

private fun Modifier.catchBounce(landing: SceneClock?): Modifier {
    if (landing == null) return this
    return graphicsLayer {
        val scale = keyframes(landing.progress(0.468f, 0.132f), 0f to 0.86f, 0.45f to 1.09f, 1f to 1f)
        scaleX = scale
        scaleY = scale
    }
}

private fun Modifier.swelling(sizzle: SceneClock?): Modifier {
    if (sizzle == null) return this
    return graphicsLayer {
        val scale = keyframes(sizzle.progress(0f, SIZZLE_SECONDS).pow(2), 0f to 1f, 0.6f to 1.14f, 1f to 1.5f)
        scaleX = scale
        scaleY = scale
    }
}

@Preview(name = "HotPotatoHoldScreen – Calm", showBackground = true, widthDp = 396, heightDp = 860)
@Composable
private fun HotPotatoHoldScreenPreview() {
    HotPotatoHoldScreen(previewTurn(PotatoLook.CALM), { 0.4f })
}

@Preview(name = "HotPotatoHoldScreen – Dark, critical", showBackground = true, widthDp = 396, heightDp = 860, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HotPotatoHoldScreenDarkPreview() {
    HotPotatoHoldScreen(previewTurn(PotatoLook.CRITICAL), { 0.4f })
}

@Preview(name = "HotPotatoHoldScreen – Hot, short phone", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun HotPotatoHoldScreenShortPreview() {
    HotPotatoHoldScreen(previewTurn(PotatoLook.HOT), { 0.4f })
}
