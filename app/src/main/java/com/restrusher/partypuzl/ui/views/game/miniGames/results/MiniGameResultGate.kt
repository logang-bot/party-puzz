package com.restrusher.partypuzl.ui.views.game.miniGames.results

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay

/** Long enough to see how the game ended before the results flash in. */
private const val END_BEAT_MS = 1200L

/**
 * Shows the results screen once a game has [ended], after a short beat so the final board is
 * seen first ([beatMs]); [skipBeat] shows it straight away. [spec] is read only once the screen shows.
 */
@Composable
internal fun MiniGameResultGate(
    ended: Boolean,
    spec: () -> MiniGameResultSpec,
    onContinue: () -> Unit,
    skipBeat: Boolean = false,
    beatMs: Long = END_BEAT_MS
) {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(ended) {
        if (!ended) return@LaunchedEffect
        delay(beatMs)
        shown = true
    }
    if (ended && (shown || skipBeat)) {
        val result = remember { spec() }
        MiniGameResultScreen(spec = result, onContinue = onContinue)
    }
}
