package com.restrusher.partypuzl.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

/**
 * The dark colours, whatever the app's theme, for content laid over an always-dark game scene.
 * Unlike [PartyPuzlTheme] it leaves the system bars alone.
 */
@Composable
internal fun DarkSceneTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalDarkTheme provides true, LocalAppColors provides DarkAppColors) {
        MaterialTheme(colorScheme = darkScheme, typography = MaterialTheme.typography, content = content)
    }
}
