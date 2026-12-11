package vn.autocube.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import vn.autocube.R
import vn.autocube.cube.SolveSession

/** Read-only view of the verified plan. Expanding it never confirms a physical move. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SolutionOverview(session: SolveSession) {
    if (session.moves.isEmpty()) return
    val notation = remember(session.moves) { session.moves.joinToString(" ") }
    var expanded by rememberSaveable(session.initial.facelets, notation) { mutableStateOf(false) }
    val expansionLabel = stringResource(if (expanded) R.string.solution_collapse else R.string.solution_expand)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column {
            Surface(
                onClick = { expanded = !expanded },
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth().semantics {
                    stateDescription = expansionLabel
                    role = Role.Button
                }
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(stringResource(R.string.solution_all), Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text(stringResource(R.string.solution_count, session.moves.size),
                            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
                        Text(if (expanded) "−" else "+", Modifier.clearAndSetSemantics {},
                            style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.secondary)
                    }
                    if (!expanded) Text(notation, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            AnimatedVisibility(expanded) {
                Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(stringResource(R.string.solution_reference), style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        session.moves.forEachIndexed { index, move ->
                            val current = index == session.confirmed
                            val done = index < session.confirmed
                            val status = stringResource(when {
                                done -> R.string.solution_done
                                current -> R.string.solution_current
                                else -> R.string.solution_pending
                            })
                            val description = stringResource(R.string.solution_move_description, index + 1, move.toString(), status)
                            Surface(
                                color = if (current) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(if (current) 2.dp else 1.dp,
                                    if (current) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.widthIn(min = 60.dp).clearAndSetSemantics { contentDescription = description }
                            ) {
                                Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(stringResource(if (done) R.string.solution_index_done else R.string.solution_index, index + 1),
                                        style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(move.toString(), fontFamily = FontFamily.Monospace, fontWeight = FontWeight.SemiBold,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = if (done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }
                    Text(stringResource(R.string.solution_notation_help), style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
