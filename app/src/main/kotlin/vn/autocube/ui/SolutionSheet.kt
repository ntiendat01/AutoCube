package vn.autocube.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import vn.autocube.R
import vn.autocube.cube.SolveSession

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SolutionSheet(session: SolveSession, dismiss: () -> Unit, select: ((Int) -> Unit)? = null,
                  viewed: Int = session.confirmed, busy: Boolean = false, complete: (() -> Unit)? = null) {
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val grid = rememberLazyGridState()
    val large = LocalDensity.current.fontScale > 1.3f
    var finishing by remember(session.revision) { mutableStateOf(false) }
    var notation by remember { mutableStateOf(false) }
    LaunchedEffect(viewed) { grid.scrollToItem(viewed.coerceAtMost(session.moves.lastIndex).coerceAtLeast(0)) }
    ModalBottomSheet(onDismissRequest = dismiss, sheetState = state,
        containerColor = MaterialTheme.colorScheme.surfaceContainer) {
        Column(Modifier.fillMaxWidth().heightIn(max = 560.dp).padding(horizontal = 20.dp)) {
            if (large) {
                Text(stringResource(R.string.solution_all),style = MaterialTheme.typography.titleLarge)
                Text(stringResource(R.string.solution_count,session.moves.size),color = MaterialTheme.colorScheme.secondary)
            } else Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(R.string.solution_all), Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                Text(stringResource(R.string.solution_count, session.moves.size), color = MaterialTheme.colorScheme.secondary)
            }
            Text(stringResource(if (select == null) R.string.solution_reference else R.string.tap_preview),
                Modifier.padding(vertical = 12.dp), style = MaterialTheme.typography.bodyMedium)
            LazyVerticalGrid(columns = GridCells.Adaptive(if (large) 96.dp else 64.dp), state = grid,
                modifier = Modifier.weight(1f,fill = false),
                horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(session.moves) { index, move ->
                    MoveTile(session,index, selected = index == viewed, onClick = select?.let { { it(index) } })
                }
            }
            if (complete != null) {
                Spacer(Modifier.height(12.dp))
                PrimaryAction(stringResource(R.string.finish_solution), !busy) { finishing = true }
            }
            Row {
                Box(Modifier.weight(1f)) {
                    SecondaryAction(stringResource(R.string.notation_help)) { notation=true }
                }
                Box(Modifier.weight(1f)) { SecondaryAction(stringResource(R.string.close), onClick = dismiss) }
            }

        }
    }
    if (finishing && complete != null) AlertDialog(
        onDismissRequest = { if (!busy) finishing = false },
        title = { Text(stringResource(R.string.finish_solution_question)) },
        text = { Text(stringResource(R.string.finish_solution_help), Modifier.verticalScroll(rememberScrollState())) },
        confirmButton = {
            TextButton(onClick = complete, enabled = !busy,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.secondary)) {
                Text(stringResource(R.string.cube_solved))
            }
        },
        dismissButton = {
            TextButton(onClick = { finishing = false }, enabled = !busy,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.secondary)) {
                Text(stringResource(R.string.finish_solution_continue))
            }
        })
    if (notation) AlertDialog(onDismissRequest = { notation=false },
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        title = { Text(stringResource(R.string.notation_help)) },
        text = { Text(stringResource(R.string.solution_notation_help),Modifier.verticalScroll(rememberScrollState())) },
        confirmButton = { TextButton(onClick = { notation=false },colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.secondary)) {
            Text(stringResource(R.string.close))
        } })

}

@Composable
internal fun MoveTile(session: SolveSession, index: Int, selected: Boolean, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    val done = index < session.confirmed
    val status = stringResource(when {
        done -> R.string.solution_done
        index == session.confirmed -> R.string.solution_current
        else -> R.string.solution_pending
    })
    val description = stringResource(R.string.solution_move_description,index+1,session.moves[index].toString(),status)
    val color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
    val border = BorderStroke(if (selected) 2.dp else 1.dp,
        if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant)
    val content: @Composable () -> Unit = {
        Column(Modifier.padding(horizontal = 10.dp,vertical = 6.dp), horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
            Text(stringResource(when {
                done -> R.string.solution_index_done
                index == session.confirmed && !selected -> R.string.solution_index_current
                else -> R.string.solution_index
            },index+1),
                modifier = Modifier.clearAndSetSemantics {}, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(session.moves[index].toString(), modifier = Modifier.clearAndSetSemantics {}, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
        }
    }
    val label = if (selected && onClick != null) stringResource(R.string.guide_viewing, description) else description
    val accessible = modifier.heightIn(min = 56.dp).semantics(mergeDescendants = true) {
        contentDescription = label
        if (onClick != null) role = Role.Tab
        this.selected = selected
    }
    if (onClick == null) Surface(modifier = accessible, shape = MaterialTheme.shapes.medium,
        color = color, border = border, content = content)
    else Surface(onClick = onClick, modifier = accessible, shape = MaterialTheme.shapes.medium,
        color = color, border = border, content = content)
}
