package com.restrusher.partypuzl.ui.views.game.miniGames.common

import android.content.res.Configuration
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.restrusher.partypuzl.ui.theme.DarkSceneTheme
import com.restrusher.partypuzl.ui.theme.MiniGameSceneBase
import com.restrusher.partypuzl.ui.theme.playerTint
import com.restrusher.partypuzl.ui.views.game.common.MiniGameCountdownOverlay

/** How long the cover takes to clear once the countdown ends. Games start after it. */
internal const val COUNTDOWN_REVEAL_MS = 400L

private const val REVEAL_MS = COUNTDOWN_REVEAL_MS.toInt()

/** The 3-2-1-Go: whether it is still [running], and the number it shows. */
@Immutable
internal data class SceneCountdown(val running: Boolean, val value: Int)

/** Puts the 3-2-1-Go over a game scene, blurring the scene by [blur] until it clears. */
@Composable
internal fun CountdownCover(
    countdown: SceneCountdown,
    modifier: Modifier = Modifier,
    blur: Dp = 40.dp,
    content: @Composable () -> Unit
) {
    Box(modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().obscured(countdown.running, blur)) { content() }
        AnimatedVisibility(visible = countdown.running, enter = fadeIn(tween(REVEAL_MS)), exit = fadeOut(tween(REVEAL_MS))) {
            DarkSceneTheme { MiniGameCountdownOverlay(countdown.value, Modifier.fillMaxSize()) }
        }
    }
}

/** Blur does nothing before Android 12, so older phones get a near-solid cover instead. */
@Composable
private fun Modifier.obscured(obscured: Boolean, blur: Dp): Modifier {
    val amount by animateFloatAsState(if (obscured) 1f else 0f, tween(REVEAL_MS), label = "obscured")
    if (amount == 0f) return this
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) return blur(blur * amount)
    return drawWithContent {
        drawContent()
        drawRect(MiniGameSceneBase.copy(alpha = 0.95f * amount))
    }
}

@Preview(name = "CountdownCover", showBackground = true, widthDp = 396, heightDp = 860)
@Composable
private fun CountdownCoverPreview() {
    CountdownCover(SceneCountdown(running = true, value = 2)) { MiniGameScene(playerTint(0).primary) {} }
}

@Preview(name = "CountdownCover – Dark, go", showBackground = true, widthDp = 396, heightDp = 860, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CountdownCoverDarkPreview() {
    CountdownCover(SceneCountdown(running = true, value = 0)) { MiniGameScene(playerTint(1).primary) {} }
}
