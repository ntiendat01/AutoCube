package vn.autocube.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import vn.autocube.AppState
import vn.autocube.AppViewModel
import vn.autocube.DraftProgress
import vn.autocube.R
import vn.autocube.cube.Cube

@Composable
fun HomeScreen(state: AppState, vm: AppViewModel, onNew: () -> Unit) {
    val progress = remember(state.draft, state.samples) { DraftProgress.inspect(state.draft, state.samples) }
    val saved = state.previous != null || state.session != null || progress.hasDraft
    val actions: @Composable () -> Unit = {
        if (saved) {
            PrimaryAction(stringResource(R.string.continue_session), !state.busy, vm::resume)
            SecondaryAction(stringResource(R.string.new_cube), !state.busy, onNew)
        } else {
            PrimaryAction(stringResource(R.string.scan), !state.busy, vm::openScan)
            SecondaryAction(stringResource(R.string.manual), !state.busy, vm::openReview)
        }
    }
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.TopCenter) {
        if (maxWidth >= 600.dp && maxWidth > maxHeight) {
            Row(Modifier.widthIn(max = 1000.dp).fillMaxSize().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (saved) HomeSummary(state, progress) else HomeTitle()
                    PreviousPlanBanner(state, vm)
                }
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    actions()
                    OfflineLabel()
                }
            }
        } else {
            Column(Modifier.widthIn(max = 640.dp).fillMaxSize()) {
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    OfflineLabel()
                    if (saved) {
                        SoftPanel { HomeSummary(state, progress) }
                        PreviousPlanBanner(state, vm)
                        CubeViewport(state.session?.predicted ?: Cube.SOLVED, compact = true)
                    } else {
                        HomeTitle()
                        CubeViewport(Cube.SOLVED)
                    }
                }
                Surface(shadowElevation = 4.dp) {
                    Column(Modifier.fillMaxWidth().padding(12.dp)) { actions() }
                }
            }
        }
    }
}

@Composable
private fun HomeSummary(state: AppState, progress: DraftProgress) {
    Text(stringResource(R.string.saved_session), style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.secondary)
    val session = state.session
    if (session != null) {
        Text(stringResource(R.string.confirmed, session.confirmed, session.moves.size),
            style = MaterialTheme.typography.headlineMedium)
        Text(if (session.finished) stringResource(R.string.home_check_cube)
            else stringResource(R.string.home_next_step, session.confirmed + 1,
                session.moves.size, session.moves[session.confirmed].toString()))
        LinearProgressIndicator(progress = { session.confirmed.toFloat() / session.moves.size.coerceAtLeast(1) },
            modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.secondary)
    } else {
        Text(stringResource(if (progress.scanned > 0) R.string.home_scanned else R.string.home_entered,
            if (progress.scanned > 0) progress.scanned else progress.entered),
            style = MaterialTheme.typography.headlineMedium)
        if (progress.missing > 0) Text(stringResource(R.string.home_missing, progress.missing))
        Text(if (progress.scanned in 1..5 && progress.nextFace != null)
            stringResource(R.string.home_next_face, faceName(progress.nextFace))
            else stringResource(R.string.home_check_colors))
    }
}

@Composable
private fun HomeTitle() {
    Text(stringResource(R.string.home_title), style = MaterialTheme.typography.displaySmall)
    Text(stringResource(R.string.home_subtitle), style = MaterialTheme.typography.displaySmall,
        color = MaterialTheme.colorScheme.secondary)
}

@Composable
private fun OfflineLabel() {
    Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.primaryContainer) {
        Text(stringResource(R.string.offline), Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
    }
}
