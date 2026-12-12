package vn.autocube.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import vn.autocube.R
import vn.autocube.cube.Face
import vn.autocube.vision.FaceObservation

@Composable
fun FaceConfirmation(
    face: Face,
    frame: FaceObservation,
    busy: Boolean,
    onSave: (String, Set<Int>) -> Unit,
    onRetake: () -> Unit
) {
    val needsCheck = remember(frame) { frame.guesses.indices.filter { it != 4 && frame.guesses[it].uncertain } }
    var selected by remember(frame) { mutableIntStateOf(needsCheck.firstOrNull() ?: 0) }
    var edited by remember(frame) { mutableStateOf(emptySet<Int>()) }
    var labels by remember(frame) { mutableStateOf(frame.guesses.map { it.face }) }
    val pending = needsCheck.filterNot { it in edited }
    Text(stringResource(R.string.confirm_colors), style = MaterialTheme.typography.titleLarge)
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Column(Modifier.widthIn(max = 208.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(3) { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(3) { column ->
                        val i = row * 3 + column
                        val color = labels[i]
                        val name = stringResource(ColorNames[color.ordinal])
                        val desc = stringResource(R.string.cell, faceName(face), row+1, column+1, name)
                        val shape = RoundedCornerShape(9.dp)
                        val status = when {
                            i == 4 -> stringResource(R.string.center_locked)
                            i in pending -> stringResource(R.string.verify_color)
                            else -> null
                        }
                        Box(Modifier.weight(1f).aspectRatio(1f)
                            .background(StickerColors[color.ordinal], shape)
                            .border(if (selected == i) 4.dp else 1.dp, Ink, shape)
                            .clickable(enabled = !busy && i != 4) { selected = i }
                            .semantics {
                                contentDescription = desc
                                this.selected = selected == i
                                if (status != null) stateDescription = status
                            }, contentAlignment = Alignment.Center) {
                            if (i in pending || i == 4) {
                                Text(if (i == 4) face.name else stringResource(R.string.question_mark),
                                    color = Ink, modifier = Modifier.background(Mint, RoundedCornerShape(6.dp))
                                        .padding(horizontal = 6.dp))
                            }
                        }
                    }
                }
            }
        }
    }
    Text(stringResource(if (pending.isEmpty()) R.string.edit_colors else R.string.scan_edit_help))
    Face.entries.chunked(3).forEach { row ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            row.forEach { color ->
                OutlinedButton(
                    onClick = {
                        labels = labels.toMutableList().also { it[selected] = color }
                        edited = edited + selected
                        pending.firstOrNull { it !in edited }?.let { selected = it }
                    },
                    enabled = !busy,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.secondary),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp), contentPadding = PaddingValues(4.dp)
                ) { ColorLabel(stringResource(ColorNames[color.ordinal]), StickerColors[color.ordinal]) }
            }
        }
    }
    PrimaryAction(stringResource(R.string.save_face), !busy && pending.isEmpty()) {
        onSave(labels.joinToString("") { it.name }, edited)
    }
    SecondaryAction(stringResource(R.string.recapture), !busy, onRetake)
}
