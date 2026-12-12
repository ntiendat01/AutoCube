package vn.autocube.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import vn.autocube.*
import vn.autocube.R

@Composable
fun RecoveryDialog(state: AppState, vm: AppViewModel) {
    if (!state.recovery) return
    val session = state.session ?: return
    AlertDialog(onDismissRequest = vm::dismissRecovery, containerColor = MaterialTheme.colorScheme.surfaceContainer,
        title = { Text(stringResource(when (state.recoveryPage) {
            RecoveryPage.Choices -> R.string.recovery
            RecoveryPage.Mistake -> R.string.mistake_question
            RecoveryPage.Compare -> R.string.compare_states
        })) },
        text = {
            Column(Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                when (state.recoveryPage) {
                    RecoveryPage.Choices -> {
                        Text(stringResource(R.string.recovery_pick))
                        SecondaryAction(stringResource(R.string.grip_wrong), !state.busy, vm::realign)
                        if (session.confirmed > 0) SecondaryAction(stringResource(R.string.mistake), !state.busy) {
                            vm.recoveryPage(RecoveryPage.Mistake)
                        }
                        SecondaryAction(stringResource(R.string.compare_states), !state.busy) {
                            vm.recoveryPage(RecoveryPage.Compare)
                        }
                        SecondaryAction(stringResource(R.string.rescan_current), !state.busy, vm::startRecovery)
                    }
                    RecoveryPage.Mistake -> {
                        Text(stringResource(R.string.mistake_explain, session.confirmed))
                        PrimaryAction(stringResource(R.string.not_turned), !state.busy) {
                            vm.undo(session.revision, session.confirmed)
                        }
                        SecondaryAction(stringResource(R.string.already_turned), !state.busy, vm::dismissRecovery)
                        SecondaryAction(stringResource(R.string.unsure_rescan), !state.busy, vm::startRecovery)
                    }
                    RecoveryPage.Compare -> {
                        var after by rememberSaveable(session.revision) { mutableStateOf(false) }
                        val next = session.moves.getOrNull(session.confirmed)
                        Text(stringResource(R.string.compare_help))
                        Text(stringResource(if (after && next != null) R.string.after_move else R.string.saved_state),
                            style = MaterialTheme.typography.titleLarge)
                        CubeViewport(if (after && next != null) session.predicted.apply(next) else session.predicted, compact = true)
                        Orientation()
                        if (next != null) SecondaryAction(stringResource(if (after) R.string.show_saved else R.string.show_next)) {
                            after = !after
                        }
                        SecondaryAction(stringResource(R.string.realign), !state.busy, vm::realign)
                        SecondaryAction(stringResource(R.string.unsure_rescan), !state.busy, vm::startRecovery)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = vm::dismissRecovery, enabled = !state.busy,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.secondary)) {
                Text(stringResource(R.string.close))
            }
        })
}

@Composable
fun ResumeCheck(state: AppState, vm: AppViewModel) {
    SoftPanel {
        Text(stringResource(R.string.resume_question), style = MaterialTheme.typography.titleLarge)
        Text(stringResource(R.string.resume_help))
        PrimaryAction(stringResource(R.string.unchanged), !state.busy, vm::unchangedSincePause)
        SecondaryAction(stringResource(R.string.unsure_rescan), !state.busy, vm::startRecovery)
        SecondaryAction(stringResource(R.string.compare_states), !state.busy) {
            vm.recover()
            vm.recoveryPage(RecoveryPage.Compare)
        }
    }
}

@Composable
fun PreviousPlanBanner(state: AppState, vm: AppViewModel) {
    if (state.previous == null) return
    var confirm by rememberSaveable { mutableStateOf(false) }
    SoftPanel {
        Text(stringResource(R.string.previous_kept), style = MaterialTheme.typography.titleLarge)
        Text(stringResource(R.string.previous_help))
        SecondaryAction(stringResource(R.string.restore_previous), !state.busy) { confirm = true }
    }
    if (confirm) AlertDialog(onDismissRequest = { confirm = false }, containerColor = MaterialTheme.colorScheme.surfaceContainer,
        text = { Text(stringResource(R.string.restore_warning)) },
        confirmButton = {
            TextButton(onClick = { confirm = false; vm.restorePrevious() }, enabled = !state.busy,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.secondary)) {
                Text(stringResource(R.string.restore_previous))
            }
        }, dismissButton = {
            TextButton(onClick = { confirm = false },
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.secondary)) {
                Text(stringResource(R.string.cancel))
            }
        })
}
