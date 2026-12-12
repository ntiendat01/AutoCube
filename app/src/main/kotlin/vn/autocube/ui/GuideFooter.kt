package vn.autocube.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import vn.autocube.R

@Composable
internal fun GuideFooter(busy: Boolean, playing: Boolean, reference: Boolean,
                         replay: () -> Unit, current: () -> Unit, confirm: () -> Unit, recover: () -> Unit) {
    val replayLabel = stringResource(R.string.replay)
    val returnLabel = stringResource(R.string.return_current)
    Surface(color = MaterialTheme.colorScheme.surface,shadowElevation = 4.dp) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp,vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            if (busy) LinearProgressIndicator(Modifier.fillMaxWidth(),color = MaterialTheme.colorScheme.secondary)
            Row(Modifier.widthIn(max = 640.dp).fillMaxWidth(),horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = replay,enabled = !playing && !busy,
                    modifier = Modifier.weight(1f).heightIn(min = 58.dp).semantics { contentDescription=replayLabel },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.secondary)) {
                    Text(stringResource(R.string.replay_short),Modifier.clearAndSetSemantics {},style = MaterialTheme.typography.bodyMedium)
                }
                Box(Modifier.weight(1.25f)) {
                    if (reference) Button(onClick = current,enabled = !busy,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 58.dp).semantics { contentDescription=returnLabel },
                        shape = MaterialTheme.shapes.large,contentPadding = PaddingValues(horizontal = 16.dp,vertical = 12.dp)) {
                        Text(stringResource(R.string.current_step_short),Modifier.clearAndSetSemantics {})
                    } else PrimaryAction(stringResource(R.string.confirm_move),!busy && !playing,confirm)
                }
            }
            SecondaryAction(stringResource(R.string.mismatch),!busy,recover)
        }
    }
}
