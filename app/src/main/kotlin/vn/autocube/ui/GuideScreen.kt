package vn.autocube.ui

import androidx.activity.compose.BackHandler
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
import vn.autocube.AppState
import vn.autocube.AppViewModel
import vn.autocube.R

@Composable
fun GuideScreen(state: AppState, vm: AppViewModel, onBack: () -> Unit) {
    val session = state.session ?: return
    if (session.finished) return
    var preview by rememberSaveable(session.revision) { mutableStateOf<Int?>(null) }
    var all by rememberSaveable { mutableStateOf(false) }
    val slow = LocalExperience.current.slow
    val change = LocalExperienceChange.current
    val options = LocalExperience.current
    val index = preview ?: session.confirmed
    val step = remember(session, index) { GuideStep(session, index) }
    val play = rememberPlayback(step, slow)
    BackHandler(step.reference && !all) { preview = null }
    fun select(next: Int) {
        if (!state.busy && next in session.moves.indices) preview = next.takeIf { it != session.confirmed }
    }
    fun replay() { if (!state.busy) play.replay(slow) }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        GuideHeader(play, onBack)
        GuideContent(play, state, vm, slow, { change(options.copy(slow = it)) }, ::select, ::replay, { all = true })
    }
    if (all) SolutionSheet(session, dismiss = { all = false },
        select = { select(it); all = false }, viewed = index, busy = state.busy,
        complete = { vm.completeFromOverview(session.revision, session.confirmed) })
}

@Composable
private fun GuideContent(
    play: GuidePlayback, state: AppState, vm: AppViewModel, slow: Boolean, setSlow: (Boolean) -> Unit,
    select: (Int) -> Unit, replay: () -> Unit, all: () -> Unit
) {
    val step = play.step
    val session = step.session
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        val wide = maxWidth >= 600.dp && maxWidth > maxHeight
        val compact = maxHeight < 560.dp
        val plan: @Composable () -> Unit = {
            LinearProgressIndicator(progress = { session.confirmed.toFloat() / session.moves.size },
                modifier = Modifier.fillMaxWidth().height(4.dp), color = MaterialTheme.colorScheme.secondary,
                trackColor = MaterialTheme.colorScheme.outlineVariant)
            UpcomingMoves(step, select, all)
        }
        val settings: @Composable () -> Unit = {
            PlaybackSpeed(slow, setSlow, !play.playing)
            if (!step.reference && session.confirmed > 0)
                SecondaryAction(stringResource(R.string.previous_step), !state.busy && !play.playing, vm::openHistory)
        }
        val footer: @Composable () -> Unit = {
            GuideFooter(play, state.busy, replay, select,
                { vm.confirm(session.revision, session.confirmed) }, vm::recover)
        }
        val scroll = rememberScrollState()
        LaunchedEffect(step) { scroll.scrollTo(0) }
        if (wide) Row(Modifier.widthIn(max = 1100.dp).fillMaxSize().padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            Column(Modifier.weight(1.15f).verticalScroll(rememberScrollState())) {
                InteractiveCube(play, true, !state.busy, replay, select)
            }
            Column(Modifier.weight(1f).fillMaxHeight()) {
                Column(Modifier.weight(1f).verticalScroll(scroll),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MoveInstructions(step.move, compact = true)
                    plan()
                    settings()
                }
                footer()
            }
        } else Column(Modifier.widthIn(max = 640.dp).fillMaxSize()) {
            Column(Modifier.weight(1f).verticalScroll(scroll)
                .padding(horizontal = 20.dp, vertical = if (compact) 4.dp else 8.dp),
                verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 8.dp)) {
                plan()
                MoveInstructions(step.move)
                InteractiveCube(play, compact, !state.busy, replay, select)
                settings()
            }
            footer()
        }
    }
}
