package com.restrusher.partypuzl.ui.views.game.miniGames.common

import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.platform.LocalContext

/** True when the system animator scale is off, which is Android's "reduce motion". */
@Composable
internal fun rememberReduceMotion(): Boolean {
    val resolver = LocalContext.current.contentResolver
    return remember(resolver) {
        Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
}

/**
 * Run an animation in this context to play it even with reduce motion on, where the system would
 * otherwise skip straight to its end. Only for the plain fades that stand in for real motion.
 */
internal object FullSpeedMotion : MotionDurationScale {
    override val scaleFactor: Float = 1f
}
