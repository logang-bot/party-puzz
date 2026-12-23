package com.restrusher.partypuzl.ui.views.game.miniGames.shapeMaster

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp

private val PadTop = 160.dp
private val PadBottom = 100.dp

/** What the finger does, with points in dp from the dot. */
@Immutable
internal data class InkActions(
    val onStart: (Offset) -> Unit = {},
    val onMove: (Offset) -> Unit = {},
    val onEnd: () -> Unit = {},
    val onCancel: () -> Unit = {}
)

/** The invisible area that takes the drawing. The line starts where the finger lands, and other fingers are ignored. */
@Composable
internal fun ShapeDrawPad(actions: InkActions, modifier: Modifier = Modifier) {
    val latest by rememberUpdatedState(actions)
    Box(
        modifier
            .fillMaxSize()
            .padding(top = PadTop, bottom = PadBottom)
            .pointerInput(Unit) { awaitEachGesture { followFinger(latest) } }
    )
}

private suspend fun AwaitPointerEventScope.followFinger(actions: InkActions) {
    val down = awaitFirstDown()
    down.consume()
    actions.onStart(fromDot(down.position))
    var change = nextChange(down)
    while (change != null && !change.changedToUpIgnoreConsumed()) {
        moveAlong(change, actions)
        change = nextChange(down)
    }
    if (change == null || change.isConsumed) actions.onCancel() else actions.onEnd()
}

private suspend fun AwaitPointerEventScope.nextChange(down: PointerInputChange): PointerInputChange? =
    awaitPointerEvent().changes.firstOrNull { it.id == down.id }

/** Includes the points the system batched between frames, so a fast line stays round. */
@OptIn(ExperimentalComposeUiApi::class)
private fun AwaitPointerEventScope.moveAlong(change: PointerInputChange, actions: InkActions) {
    change.historical.forEach { actions.onMove(fromDot(it.position)) }
    actions.onMove(fromDot(change.position))
    change.consume()
}

private fun AwaitPointerEventScope.fromDot(position: Offset): Offset {
    val dot = Offset(size.width / 2f, (ShapeDotY - PadTop).toPx())
    return (position - dot) / density
}
