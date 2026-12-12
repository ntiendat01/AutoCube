package vn.autocube.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import vn.autocube.AppState
import vn.autocube.AppViewModel
import vn.autocube.R

@Composable
fun HistoryScreen(state: AppState, vm: AppViewModel) {
    val session = state.session ?: return
    if (session.confirmed == 0) return
    var index by rememberSaveable(session.revision) { mutableIntStateOf(session.confirmed - 1) }
    var after by rememberSaveable(session.revision, index) { mutableStateOf(false) }
    val move = session.moves[index]
    Text(stringResource(R.string.reference_step, index + 1, session.confirmed), style = MaterialTheme.typography.titleLarge)
    Text(stringResource(R.string.reference_help))
    Text(stringResource(R.string.reference_move, move.toString(), faceName(move.face)), style = MaterialTheme.typography.headlineMedium)
    val cube = remember(session, index, after) { session.initial.apply(session.moves.take(index + if (after) 1 else 0)) }
    Text(stringResource(if (after) R.string.after_move else R.string.before_move))
    CubeViewport(cube, compact = true)
    Orientation()
    SecondaryAction(stringResource(if (after) R.string.before_move else R.string.after_move)) { after = !after }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.weight(1f)) {
            SecondaryAction(stringResource(R.string.earlier_step), index > 0) { index-- }
        }
        Box(Modifier.weight(1f)) {
            SecondaryAction(stringResource(R.string.later_step), index < session.confirmed - 1) { index++ }
        }
    }
    PrimaryAction(stringResource(R.string.return_current), !state.busy, vm::leaveHistory)
}
