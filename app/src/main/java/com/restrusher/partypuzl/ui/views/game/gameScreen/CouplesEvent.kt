package com.restrusher.partypuzl.ui.views.game.gameScreen

import androidx.annotation.StringRes

sealed class CouplesEvent {
    data object GiveAKiss : CouplesEvent()
    data object ChooseKissers : CouplesEvent()
    data class MakeALoveDeclaration(val targetPlayerName: String) : CouplesEvent()
    data class ActOfLove(val requesterPlayerName: String) : CouplesEvent()
    data object ChooseLovers : CouplesEvent()

    /** Waits for the winner to tap one of [candidates], which turns it into [ServantChosen]. */
    data class PickServant(val candidates: List<String>) : CouplesEvent()

    /** Runs as a sticky dare on the servant once the outcome is closed. */
    data class ServantChosen(val servantName: String) : CouplesEvent()

    /** A deck line that carries no mechanics — the text is the whole outcome. */
    data class FlavourReward(@StringRes val textRes: Int) : CouplesEvent()

    data class FlavourPunishment(@StringRes val textRes: Int) : CouplesEvent()
}

val CouplesEvent.category: EventCategory
    get() = when (this) {
        is CouplesEvent.MakeALoveDeclaration,
        is CouplesEvent.ActOfLove,
        is CouplesEvent.FlavourPunishment -> EventCategory.PUNISHMENT
        is CouplesEvent.GiveAKiss,
        is CouplesEvent.ChooseKissers,
        is CouplesEvent.ChooseLovers,
        is CouplesEvent.PickServant,
        is CouplesEvent.ServantChosen,
        is CouplesEvent.FlavourReward -> EventCategory.REWARD
    }
