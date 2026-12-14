package vn.autocube.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import vn.autocube.R
import vn.autocube.cube.Move

@Composable
internal fun turnText(move: Move) = stringResource(when (move.turns) {
    2 -> R.string.turn_half
    3 -> R.string.turn_counter
    else -> R.string.turn_clockwise
})

@Composable
internal fun MoveInstructions(move: Move, compact: Boolean = false) {
    val helpLabel = stringResource(R.string.rotation_help_title)
    var help by remember { mutableStateOf(false) }
    if (compact) Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.cube_inspector_title, move.toString(), faceName(move.face)),Modifier.weight(1f),style = MaterialTheme.typography.titleLarge)
            TextButton(onClick = { help=true },modifier = Modifier.size(48.dp).semantics { contentDescription=helpLabel },
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.secondary)) {
                Text(stringResource(R.string.help_symbol),Modifier.clearAndSetSemantics {})
            }
        }
        Text(turnText(move),style = MaterialTheme.typography.bodyMedium,color = MaterialTheme.colorScheme.onSurfaceVariant)
    } else Row(Modifier.fillMaxWidth(),horizontalArrangement = Arrangement.spacedBy(12.dp),verticalAlignment = Alignment.CenterVertically) {
        Surface(shape = MaterialTheme.shapes.large,color = MaterialTheme.colorScheme.primaryContainer) {
            Text(move.toString(),Modifier.padding(horizontal = 14.dp,vertical = 10.dp),fontSize = 32.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer)
        }
        Column(Modifier.weight(1f),verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(R.string.turn_face,faceName(move.face)),style = MaterialTheme.typography.titleLarge)
            Text(turnText(move),style = MaterialTheme.typography.bodyMedium,color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        TextButton(onClick = { help=true },modifier = Modifier.size(48.dp).semantics { contentDescription=helpLabel },contentPadding = PaddingValues(0.dp),
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.secondary)) {
            Text(stringResource(R.string.help_symbol),Modifier.clearAndSetSemantics {},style = MaterialTheme.typography.titleLarge)
        }
    }
    if (help) AlertDialog(onDismissRequest = { help=false },containerColor = MaterialTheme.colorScheme.surfaceContainer,
        title = { Text(stringResource(R.string.rotation_help_title)) },
        text = { Text(stringResource(R.string.rotation_perspective)) },
        confirmButton = { TextButton(onClick = { help=false },colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.secondary)) {
            Text(stringResource(R.string.close))
        } })
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PlaybackSpeed(slow: Boolean, change: (Boolean) -> Unit, enabled: Boolean) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp),verticalArrangement = Arrangement.Center) {
        Text(stringResource(R.string.playback_speed),Modifier.padding(top = 18.dp),
            style = MaterialTheme.typography.bodyMedium,color = MaterialTheme.colorScheme.onSurfaceVariant)
        FilterChip(selected = !slow,onClick = { change(false) },enabled = enabled,
            modifier = Modifier.heightIn(min = 48.dp),label = { Text(stringResource(R.string.speed_normal)) })
        FilterChip(selected = slow,onClick = { change(true) },enabled = enabled,
            modifier = Modifier.heightIn(min = 48.dp),label = { Text(stringResource(R.string.speed_slow)) })
    }
}
