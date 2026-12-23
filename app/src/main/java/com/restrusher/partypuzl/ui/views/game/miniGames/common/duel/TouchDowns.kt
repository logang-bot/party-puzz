package com.restrusher.partypuzl.ui.views.game.miniGames.common.duel

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.changedToDown
import androidx.compose.ui.input.pointer.pointerInput

/** Reports every finger the moment it lands, however many are already down, in dp from the top left. */
@Composable
internal fun Modifier.onTouchDown(onDown: (Offset) -> Unit): Modifier {
    val currentOnDown by rememberUpdatedState(onDown)
    return pointerInput(Unit) {
        awaitPointerEventScope {
            while (true) {
                awaitPointerEvent().changes.filter { it.changedToDown() }.forEach {
                    it.consume()
                    currentOnDown(it.position / density)
                }
            }
        }
    }
}
