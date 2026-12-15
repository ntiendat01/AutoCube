package vn.autocube.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import vn.autocube.R
import vn.autocube.cube.SolveSession

/** Align opens the same sheet as Guide. Reading the plan never changes physical progress. */
@Composable
fun SolutionOverview(session: SolveSession, busy: Boolean = false, complete: (() -> Unit)? = null) {
    if (session.moves.isEmpty()) return
    var open by rememberSaveable { mutableStateOf(false) }
    Surface(onClick = { open = true }, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp,MaterialTheme.colorScheme.outlineVariant), color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(Modifier.padding(16.dp),verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(R.string.solution_all),Modifier.weight(1f),style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.solution_count,session.moves.size),color = MaterialTheme.colorScheme.secondary)
            }
            Text(session.moves.joinToString(" "),maxLines = 1,overflow = TextOverflow.Ellipsis,
                fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    if (open) SolutionSheet(session, { open = false }, busy = busy, complete = complete)
}
