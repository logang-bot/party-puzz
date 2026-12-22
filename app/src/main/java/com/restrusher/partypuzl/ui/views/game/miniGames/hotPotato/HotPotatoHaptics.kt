package com.restrusher.partypuzl.ui.views.game.miniGames.hotPotato

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalView
import com.restrusher.partypuzl.R
import kotlinx.coroutines.delay

private const val TICK_MS = 800L

/** A soft tick at a steady rate while the potato is in play, and a buzz as it starts to sizzle. */
@Composable
internal fun HotPotatoHaptics(phase: HotPotatoPhase) {
    val view = LocalView.current
    val playing = phase == HotPotatoPhase.HOLD || phase == HotPotatoPhase.PASS
    LaunchedEffect(playing) {
        while (playing) {
            delay(TICK_MS)
            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
        }
    }
    LaunchedEffect(phase) {
        if (phase == HotPotatoPhase.BOOM) view.buzz()
    }
}

private fun View.buzz() {
    val strongest = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) HapticFeedbackConstants.REJECT else HapticFeedbackConstants.LONG_PRESS
    performHapticFeedback(strongest)
}
