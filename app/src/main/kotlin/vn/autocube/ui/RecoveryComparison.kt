package vn.autocube.ui

import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import vn.autocube.AppState
import vn.autocube.AppViewModel
import vn.autocube.R
import vn.autocube.cube.Face

/** Both predicted states share one camera. Observing never writes a checkpoint. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun RecoveryComparison(state: AppState, vm: AppViewModel) {
    val session = state.session ?: return
    var after by rememberSaveable(session.revision) { mutableStateOf(false) }
    var yaw by rememberSaveable(session.revision) { mutableFloatStateOf(0f) }
    var pitch by rememberSaveable(session.revision) { mutableFloatStateOf(0f) }
    var zoom by rememberSaveable(session.revision) { mutableFloatStateOf(1f) }
    var face by rememberSaveable(session.revision) { mutableStateOf(Face.F) }
    val view = CubeView(yaw, pitch, zoom)
    fun change(next: CubeView) { yaw = next.yaw; pitch = next.pitch; zoom = next.zoom }
    val saved = remember(session) { session.predicted }
    val next = session.moves.getOrNull(session.confirmed)
    val predicted = remember(saved, next) { next?.let { saved.apply(it) } ?: saved }
    val density = LocalDensity.current.density
    val description = stringResource(R.string.recovery_view)
    val cubeDescription = stringResource(R.string.recovery_cube_description)
    val cameraState = stringResource(R.string.view_state,
        stringResource(if (view == CubeView()) R.string.view_standard_state else R.string.view_changed_state),
        (zoom * 100).toInt())
    val canvasDescription = stringResource(R.string.recovery_cube_view, cubeDescription, cameraState)
    val stage: @Composable (Modifier) -> Unit = { modifier ->
        CubeViewport(if (after && next != null) predicted else saved,
            previous = saved.takeIf { after && next != null }, view = view, fillStage = true,
            modifier = modifier.pointerInput(density) {
                detectTransformGestures { _, pan, scale, _ ->
                    change(CubeView(yaw, pitch, zoom).orbit(pan.x / density, pan.y / density, scale))
                }
            }.clearAndSetSemantics {
                contentDescription = canvasDescription
            })
    }
    val tools: @Composable () -> Unit = {
        Text(stringResource(R.string.recovery_view_help), style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Orientation()
        FlowRow(Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)) {
            Face.entries.forEach { f ->
                val label = stringResource(R.string.recovery_change_face, faceName(f))
                FilterChip(selected = face == f, onClick = { face = f; change(CubeView.facing(f)) },
                    modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = label },
                    label = { Text(faceName(f)) })
            }
        }
    }
    val actions: @Composable () -> Unit = {
        Text(stringResource(R.string.compare_help), style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        PrimaryAction(stringResource(R.string.realign), !state.busy, vm::realign)
        SecondaryAction(stringResource(R.string.unsure_rescan), !state.busy, vm::startRecovery)
    }
    Dialog(onDismissRequest = vm::dismissRecovery, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.safeDrawingPadding().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(description, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                    TextButton(onClick = vm::dismissRecovery, enabled = !state.busy,
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.secondary)) {
                        Text(stringResource(R.string.close))
                    }
                }
                if (next != null) FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = !after, onClick = { after = false },
                        modifier = Modifier.heightIn(min = 48.dp),
                        label = { Text(stringResource(R.string.recovery_saved)) })
                    FilterChip(selected = after, onClick = { after = true },
                        modifier = Modifier.heightIn(min = 48.dp),
                        label = { Text(stringResource(R.string.recovery_next)) })
                }
                BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                    if (maxWidth >= 600.dp && maxWidth > maxHeight) {
                        Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Column(Modifier.weight(1.1f).fillMaxHeight()) {
                                stage(Modifier.weight(1f).fillMaxWidth())
                                CubeControls(saved, face, view, ::change)
                            }
                            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                tools()
                                actions()
                            }
                        }
                    } else {
                        Column(Modifier.widthIn(max = 640.dp).verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            tools()
                            stage(Modifier.widthIn(max = 374.dp).fillMaxWidth().aspectRatio(1.1f))
                            CubeControls(saved, face, view, ::change)
                            actions()
                        }
                    }
                }
            }
        }
    }
}
