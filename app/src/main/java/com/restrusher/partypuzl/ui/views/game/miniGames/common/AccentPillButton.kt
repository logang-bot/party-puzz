package com.restrusher.partypuzl.ui.views.game.miniGames.common

import android.content.res.Configuration
import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.data.preferences.ThemeMode
import com.restrusher.partypuzl.ui.theme.BrandInk
import com.restrusher.partypuzl.ui.theme.PartyPuzlTheme
import com.restrusher.partypuzl.ui.theme.TapWarAccent

/** The full-width rounded call to action every mini-game screen ends on. */
@Composable
internal fun AccentPillButton(
    text: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    @DrawableRes leadingIconRes: Int? = null,
    @DrawableRes trailingIconRes: Int? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            contentColor = BrandInk,
            disabledContainerColor = color.copy(alpha = 0.35f),
            disabledContentColor = BrandInk.copy(alpha = 0.6f)
        ),
        modifier = modifier.fillMaxWidth().height(54.dp)
    ) {
        leadingIconRes?.let { PillIcon(it) }
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelLarge,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.1.em,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
        trailingIconRes?.let { PillIcon(it) }
    }
}

@Composable
private fun PillIcon(@DrawableRes iconRes: Int) {
    Icon(painter = painterResource(iconRes), contentDescription = null, modifier = Modifier.size(18.dp))
}

@Preview(name = "AccentPillButton – Light", showBackground = true)
@Composable
private fun AccentPillButtonPreview() {
    PartyPuzlTheme(themeMode = ThemeMode.LIGHT) {
        Box(Modifier.padding(20.dp)) {
            AccentPillButton("Start", TapWarAccent.primary, {}, leadingIconRes = R.drawable.ic_play_arrow)
        }
    }
}

@Preview(name = "AccentPillButton – Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AccentPillButtonDarkPreview() {
    PartyPuzlTheme(themeMode = ThemeMode.DARK) {
        Box(Modifier.padding(20.dp)) {
            AccentPillButton("Continue", TapWarAccent.primary, {}, trailingIconRes = R.drawable.ic_keyboard_arrow_right)
        }
    }
}
