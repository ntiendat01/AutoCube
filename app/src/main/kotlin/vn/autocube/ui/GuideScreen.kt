package vn.autocube.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import vn.autocube.AppState
import vn.autocube.AppViewModel
import vn.autocube.R

@Composable
fun GuideScreen(state: AppState, vm: AppViewModel) {
    val session = state.session ?: return
    val move = session.moves.getOrNull(session.confirmed) ?: return
    val progress = remember(session.revision) { Animatable(0f) }
    var playing by remember(session.revision) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val compact = LocalConfiguration.current.screenHeightDp < 700
    val direction = stringResource(when (move.turns) { 2 -> R.string.turn_half; 3 -> R.string.turn_counter; else -> R.string.turn_clockwise })
    Column(Modifier.widthIn(max = 640.dp).fillMaxSize()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(R.string.step, session.confirmed + 1, session.moves.size), style = MaterialTheme.typography.titleLarge)
                Text(stringResource(if (progress.value == 1f) R.string.after_move else R.string.before_move),
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            LinearProgressIndicator(progress = { session.confirmed.toFloat() / session.moves.size },
            modifier = Modifier.fillMaxWidth().height(5.dp), color = MaterialTheme.colorScheme.secondary, trackColor = MaterialTheme.colorScheme.outlineVariant)
            SolutionOverview(session)
            if (compact) {
                Text("${move} · ${faceName(move.face)}", style = MaterialTheme.typography.titleLarge)
                Text(direction, style = MaterialTheme.typography.bodyMedium)
                Text(stringResource(R.string.look_at_face), style = MaterialTheme.typography.bodyMedium)
            }
            CubeViewport(session.predicted, compact = compact, move = move, progress = progress.value)
            Orientation()
            SoftPanel {
                if (!compact) Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                        Text(move.toString(), Modifier.padding(16.dp), fontSize = 32.sp, fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(stringResource(R.string.turn_face, faceName(move.face)), style = MaterialTheme.typography.titleLarge)
                        Text(direction,
                        style = MaterialTheme.typography.bodyMedium)
                    }
                }
                if (!compact) Text(stringResource(R.string.look_at_face), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                SecondaryAction(stringResource(R.string.replay), !playing && !state.busy) {
                    scope.launch {
                        playing = true
                        try { progress.snapTo(0f); progress.animateTo(1f, tween(900)) }
                        finally { playing = false }
                    }
                }
            }
            if (session.confirmed > 0) SecondaryAction(stringResource(R.string.previous_step), !state.busy && !playing, vm::openHistory)
            HelpDisclosure(stringResource(R.string.rotation_perspective))
        }
        Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 4.dp) {
            Column(Modifier.padding(horizontal = 20.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                PrimaryAction(stringResource(R.string.confirm_move), !state.busy && !playing) { vm.confirm(session.revision, session.confirmed) }
                SecondaryAction(stringResource(R.string.mismatch), !state.busy) { vm.recover() }
            }
        }
    }
}
