package vn.autocube.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import vn.autocube.R
import vn.autocube.cube.SolveSession

@Composable
internal fun UpcomingMoves(session: SolveSession, selected: Int, preview: (Int) -> Unit, all: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        BoxWithConstraints(Modifier.weight(1f)) {
            val minimum = if (androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.3f) 76f else 52f
            val count = ((maxWidth.value+6)/(minimum+6)).toInt().coerceIn(1,5)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (session.confirmed until minOf(session.confirmed+count,session.moves.size)).forEach { index ->
                    MoveTile(session,index,index == selected,{ preview(index) },Modifier.weight(1f))
                }
            }
        }
        OutlinedButton(onClick = all, modifier = Modifier.widthIn(min = 64.dp).heightIn(min = 56.dp),
            contentPadding = PaddingValues(horizontal = 8.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.secondary)) {
            Text(stringResource(R.string.all_moves_short),style = MaterialTheme.typography.bodyMedium)
        }
    }
}
