package com.restrusher.partypuzl.ui.views.customPacks.editor.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.data.local.entities.CustomEntryEntity
import com.restrusher.partypuzl.data.models.CustomEntryType
import com.restrusher.partypuzl.ui.theme.asPageInk
import com.restrusher.partypuzl.ui.theme.AccentLime
import com.restrusher.partypuzl.ui.theme.Ink
import com.restrusher.partypuzl.ui.theme.PartyPuzlTheme
import com.restrusher.partypuzl.ui.theme.Wash
import com.restrusher.partypuzl.ui.theme.appBackground
import com.restrusher.partypuzl.ui.theme.appCard
import com.restrusher.partypuzl.ui.theme.ink
import com.restrusher.partypuzl.ui.theme.wash
import com.restrusher.partypuzl.ui.views.customPacks.model.accent
import com.restrusher.partypuzl.ui.views.customPacks.model.iconRes
import com.restrusher.partypuzl.ui.views.customPacks.model.labelRes
import com.restrusher.partypuzl.ui.views.customPacks.previewTrivia
import com.restrusher.partypuzl.ui.views.customPacks.ui.AccentIconTile
import com.restrusher.partypuzl.ui.views.customPacks.ui.RowActionButton

/** One authored entry in the pack editor, showing whatever its type actually carries. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CustomEntryRow(
    entry: CustomEntryEntity,
    position: Int,
    durationLabel: String?,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = entry.type.accent
    Column(
        modifier = modifier
            .fillMaxWidth()
            .appCard(RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AccentIconTile(accent = accent, iconRes = entry.type.iconRes, size = 26)
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = stringResource(entry.type.labelRes).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = accent.asPageInk()
            )
            if (entry.type == CustomEntryType.STICKY_DARE && durationLabel != null) {
                Text(
                    text = " · $durationLabel",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.ink(Ink.Secondary)
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = position.toString().padStart(2, '0'),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.ink(Ink.Muted)
            )
        }

        Spacer(modifier = Modifier.height(9.dp))
        Text(
            text = entry.text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        if (entry.type == CustomEntryType.TRIVIA) {
            Spacer(modifier = Modifier.height(9.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TriviaOption(label = entry.optionA, isCorrect = entry.correctOption == "A")
                TriviaOption(label = entry.optionB, isCorrect = entry.correctOption == "B")
                TriviaOption(label = entry.optionC, isCorrect = entry.correctOption == "C")
                TriviaOption(label = entry.optionD, isCorrect = entry.correctOption == "D")
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            RowActionButton(
                label = stringResource(R.string.custom_pack_edit),
                iconRes = R.drawable.ic_outline_edit,
                onClick = onEdit
            )
            RowActionButton(
                label = stringResource(R.string.custom_pack_delete),
                iconRes = R.drawable.ic_delete,
                onClick = onDelete
            )
        }
    }
}

@Composable
private fun TriviaOption(label: String?, isCorrect: Boolean, modifier: Modifier = Modifier) {
    if (label.isNullOrBlank()) return
    val tone = if (isCorrect) AccentLime else MaterialTheme.colorScheme.onSurface
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
            .clip(CircleShape)
            .background(tone.wash(if (isCorrect) Wash.Hairline else Wash.Faint))
            .border(
                width = 1.dp,
                color = if (isCorrect) tone.ink(Ink.Tertiary) else tone.wash(Wash.Fill),
                shape = CircleShape
            )
            .padding(horizontal = 9.dp, vertical = 3.dp)
    ) {
        if (isCorrect) {
            Icon(
                painter = painterResource(R.drawable.ic_check),
                contentDescription = null,
                tint = AccentLime.asPageInk(),
                modifier = Modifier.size(10.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (isCorrect) AccentLime.asPageInk()
            else MaterialTheme.colorScheme.onSurface.ink(Ink.Secondary)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CustomEntryRowPreview() {
    PartyPuzlTheme {
        Column(modifier = Modifier.appBackground().padding(16.dp)) {
            CustomEntryRow(previewTrivia, 1, null, {}, {})
        }
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CustomEntryRowDarkPreview() {
    PartyPuzlTheme {
        Column(modifier = Modifier.appBackground().padding(16.dp)) {
            CustomEntryRow(previewTrivia, 1, null, {}, {})
        }
    }
}
