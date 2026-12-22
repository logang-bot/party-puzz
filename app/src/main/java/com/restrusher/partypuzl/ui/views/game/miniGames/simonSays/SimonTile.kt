package com.restrusher.partypuzl.ui.views.game.miniGames.simonSays

import android.content.res.Configuration
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.common.keyframes
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberSceneClock

private const val LIT_SCALE = 1.035f

private val TileNames = listOf(R.string.simon_says_green, R.string.simon_says_red, R.string.simon_says_blue, R.string.simon_says_yellow)

/** How a tile looks. [ANSWER] is the one that should have been tapped, shown after a mistake. */
internal enum class SimonTileLook(val bright: Boolean) {
    SLEEP(false), AWAKE(false), LIT(true), HAPPY(true), WRONG(true), ANSWER(true)
}

/** What the end of the game does to a tile: it shatters [burstAt] seconds into [clock], or never when that is null. */
@Immutable
internal data class SimonTileBreak(val clock: SceneClock, val burstAt: Float?)

/** One colour tile. It can be tapped when [onTap] is set, and only inside its own outline. */
@Composable
internal fun SimonTile(
    tile: Int,
    look: SimonTileLook,
    seconds: () -> Float,
    modifier: Modifier = Modifier,
    onTap: (() -> Unit)? = null,
    breaking: SimonTileBreak? = null
) {
    val art = remember(tile) { SimonTileArt(tile) }
    val scale by animateFloatAsState(if (look == SimonTileLook.LIT) LIT_SCALE else 1f, tween(100), label = "tileScale")
    Box(
        modifier = modifier.size(SIMON_TILE_WIDTH.dp, SIMON_TILE_HEIGHT.dp).graphicsLayer {
            transformOrigin = TransformOrigin(if (isRightTile(tile)) 0f else 1f, if (isLowTile(tile)) 0f else 1f)
            scaleX = scale
            scaleY = scale
            if (look == SimonTileLook.WRONG && breaking?.burstAt != null) translationX = headShake(breaking.clock) * density
        }
    ) {
        Canvas(Modifier.fillMaxSize()) { drawSimonTile(art, look, seconds, breaking) }
        onTap?.let { TapArea(tile, it) }
    }
}

/** The design's `ss-no`: three quick shakes of 7 dp, over by the time the tile bursts. */
private fun headShake(clock: SceneClock): Float {
    return keyframes(clock.progress(0f, 0.34f), 0f to 0f, 0.2f to -7f, 0.4f to 7f, 0.6f to -7f, 0.8f to 7f, 1f to 0f)
}

/** Reacts to the finger going down, not up, so the tile lights straight away. */
@Composable
private fun TapArea(tile: Int, onTap: () -> Unit) {
    val currentOnTap by rememberUpdatedState(onTap)
    val name = stringResource(TileNames[tile])
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(remember(tile) { SimonTileShape(tile) })
            .semantics {
                contentDescription = name
                role = Role.Button
                onClick {
                    currentOnTap()
                    true
                }
            }
            .pointerInput(tile) { detectTapGestures(onPress = { currentOnTap() }) }
    )
}

@Composable
private fun SimonTilePreviewRow(looks: List<SimonTileLook>) {
    val clock = rememberSceneClock(0.3f, frozen = true)
    Row(horizontalArrangement = Arrangement.spacedBy(24.dp), modifier = Modifier.padding(32.dp)) {
        looks.forEachIndexed { tile, look -> SimonTile(tile, look, { 0.3f }, breaking = SimonTileBreak(clock, burstAt = null)) }
    }
}

@Preview(name = "SimonTile – Sleep, awake, lit, happy", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 860)
@Composable
private fun SimonTilePreview() {
    SimonTilePreviewRow(listOf(SimonTileLook.SLEEP, SimonTileLook.AWAKE, SimonTileLook.LIT, SimonTileLook.HAPPY))
}

@Preview(name = "SimonTile – Dark, wrong and answer", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 460, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SimonTileDarkPreview() {
    SimonTilePreviewRow(listOf(SimonTileLook.WRONG, SimonTileLook.ANSWER))
}
