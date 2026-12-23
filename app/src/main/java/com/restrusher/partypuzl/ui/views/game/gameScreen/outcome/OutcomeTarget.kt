package com.restrusher.partypuzl.ui.views.game.gameScreen.outcome

import com.restrusher.partypuzl.ui.views.game.gameScreen.BarEvent
import com.restrusher.partypuzl.ui.views.game.gameScreen.CouplesEvent
import com.restrusher.partypuzl.ui.views.game.gameScreen.GameScreenState

/** Who the outcome on screen can be aimed at, or null when it has no target left to pick. */
internal val GameScreenState.outcomeTargetCandidates: List<String>?
    get() = (couplesMode.activeEvent as? CouplesEvent.PickServant)?.candidates
        ?: (barMode.activeEvent as? BarEvent.GiveDrinksPickTarget)?.candidates

/** Aims the outcome on screen at [name]. Unchanged when it isn't waiting for a target. */
internal fun GameScreenState.withOutcomeTarget(name: String): GameScreenState {
    val barEvent = barMode.activeEvent
    return when {
        couplesMode.activeEvent is CouplesEvent.PickServant ->
            copy(couplesMode = couplesMode.copy(activeEvent = CouplesEvent.ServantChosen(name)))
        barEvent is BarEvent.GiveDrinksPickTarget ->
            copy(barMode = barMode.copy(activeEvent = BarEvent.GiveDrinks(barEvent.amount, name)))
        else -> this
    }
}
