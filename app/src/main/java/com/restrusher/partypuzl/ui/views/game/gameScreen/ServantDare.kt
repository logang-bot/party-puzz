package com.restrusher.partypuzl.ui.views.game.gameScreen

import android.content.Context
import com.restrusher.partypuzl.R
import java.util.UUID

internal const val SERVANT_MINUTES = 5

/** The sticky dare that tracks how long [servantName] still has to serve [masterName]. */
internal fun Context.servantDare(servantName: String, masterName: String): ActiveStickyDare =
    ActiveStickyDare(
        id = UUID.randomUUID().toString(),
        playerName = servantName,
        presentContinuousText = getString(R.string.couples_servant_present_continuous, masterName),
        durationLabel = resources.getQuantityString(
            R.plurals.sticky_dare_duration_minutes, SERVANT_MINUTES, SERVANT_MINUTES
        ),
        totalSeconds = SERVANT_MINUTES * 60,
        remainingSeconds = SERVANT_MINUTES * 60
    )
