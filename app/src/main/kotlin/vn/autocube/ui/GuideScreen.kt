package vn.autocube.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import vn.autocube.AppState
import vn.autocube.AppViewModel
import vn.autocube.R

@Composable
fun GuideScreen(state: AppState, vm: AppViewModel) {
    val session = state.session ?: return
    if (session.finished) return
    var preview by rememberSaveable(session.revision) { mutableStateOf<Int?>(null) }
    var all by rememberSaveable { mutableStateOf(false) }
    var slow by rememberSaveable { mutableStateOf(false) }
    val index = preview ?: session.confirmed
    val reference = preview != null
    BackHandler(reference && !all) { preview = null }
    fun select(next: Int) { preview = next.takeIf { it != session.confirmed } }
    key(session.revision,index) {
        GuideTurn(state,vm,index,reference,slow,{ slow=it },{ preview=null },::select,{ all=true })
    }
    if (all) SolutionSheet(session,dismiss = { all=false },select = { select(it); all=false })
}

@Composable
private fun GuideTurn(
    state: AppState, vm: AppViewModel, index: Int, reference: Boolean,
    slow: Boolean, setSlow: (Boolean) -> Unit, current: () -> Unit,
    preview: (Int) -> Unit, all: () -> Unit
) {
    val session = state.session ?: return
    val move = session.moves[index]
    val cube = remember(session,index) { session.initial.apply(session.moves.take(index)) }
    val progress = remember { Animatable(0f) }
    var playing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    fun replay() {
        if (playing || state.busy) return
        playing = true
        scope.launch {
            try { progress.snapTo(0f); progress.animateTo(1f,tween(if (slow) 1500 else 900)) }
            finally { playing=false }
        }
    }
    LaunchedEffect(Unit) { if (reference) replay() }
    val after = progress.value == 1f
    BoxWithConstraints(Modifier.fillMaxSize(),contentAlignment = Alignment.TopCenter) {
        val wide = maxWidth >= 600.dp && maxWidth > maxHeight
        val compact = maxHeight < 650.dp
        val status: @Composable () -> Unit = {
            GuideHeader(index,session.moves.size,after,!playing && !state.busy,reference,session.confirmed) {
                scope.launch { progress.snapTo(if (after) 0f else 1f) }
            }
        }
        val plan: @Composable () -> Unit = {
            LinearProgressIndicator(progress = { session.confirmed.toFloat()/session.moves.size },
                modifier = Modifier.fillMaxWidth().height(4.dp),color = MaterialTheme.colorScheme.secondary,
                trackColor = MaterialTheme.colorScheme.outlineVariant)
            UpcomingMoves(session,index,preview,all)
        }
        val footer: @Composable () -> Unit = {
            GuideFooter(state.busy,playing,reference,::replay,current,
                { vm.confirm(session.revision,session.confirmed) },vm::recover)
        }
        if (wide) Row(Modifier.widthIn(max = 1100.dp).fillMaxSize().padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            Column(Modifier.weight(1.15f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                InteractiveCube(cube, move, progress.value, true, !playing && !state.busy, ::replay)
                Orientation()
            }
            Column(Modifier.weight(1f).fillMaxHeight()) {
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    status()
                    MoveInstructions(move,compact = true)
                    plan()
                    PlaybackSpeed(slow,setSlow,!playing)
                    if (session.confirmed > 0) SecondaryAction(stringResource(R.string.previous_step),!state.busy && !playing,vm::openHistory)
                }
                footer()
            }
        } else Column(Modifier.widthIn(max = 640.dp).fillMaxSize()) {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp,vertical = if (compact) 4.dp else 8.dp),
                verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 10.dp)) {
                status()
                plan()
                MoveInstructions(move)
                InteractiveCube(cube, move, progress.value, compact, !playing && !state.busy, ::replay)
                Orientation()
                PlaybackSpeed(slow,setSlow,!playing)
                if (session.confirmed > 0) SecondaryAction(stringResource(R.string.previous_step),!state.busy && !playing,vm::openHistory)
            }
            footer()
        }
    }
}
