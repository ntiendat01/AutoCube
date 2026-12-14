package vn.autocube.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import vn.autocube.R

/** All navigation is read-only, including when browsing back to the current step. */
@Composable
internal fun CubeInspector(
    play: GuidePlayback, replay: () -> Unit, select: (Int) -> Unit, close: () -> Unit,
    stage: @Composable (Modifier) -> Unit, grip: @Composable () -> Unit, controls: @Composable () -> Unit
) {
    val step = play.step
    val move = step.move
    Dialog(onDismissRequest = close, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            BoxWithConstraints(Modifier.safeDrawingPadding().padding(horizontal = 12.dp, vertical = 8.dp)) {
                val scroll = rememberScrollState()
                LaunchedEffect(step) { scroll.scrollTo(0) }
                val tools: @Composable () -> Unit = {
                    Column(Modifier.widthIn(max = 460.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        controls()
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            StepArrow(step, -1, select)
                            Box(Modifier.weight(1f)) {
                                PrimaryAction(stringResource(R.string.replay), !play.playing, replay)
                            }
                            StepArrow(step, 1, select)
                        }
                    }
                }
                val title: @Composable () -> Unit = {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        StepTitle(step, Modifier.weight(1f))
                        TextButton(onClick = close, modifier = Modifier.heightIn(min = 48.dp),
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.secondary)) {
                            Text(stringResource(R.string.close))
                        }
                    }
                }
                if (maxWidth > maxHeight && maxWidth >= 540.dp) {
                    val panelWidth = (maxWidth * .46f).coerceIn(240.dp, 380.dp)
                    val leftHeight = (maxHeight - 56.dp).coerceAtLeast(160.dp)
                    Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column(Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally) {
                            grip()
                            stage(Modifier.fillMaxWidth().height(leftHeight))
                        }
                        Column(Modifier.width(panelWidth).verticalScroll(scroll)) {
                            title()
                            InspectorMove(move)
                            PhaseSelector(play)
                            Spacer(Modifier.height(8.dp))
                            tools()
                        }
                    }
                } else {
                    val stageHeight = (maxHeight - 325.dp).coerceIn(230.dp, maxOf(230.dp, maxWidth * 1.4f))
                    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                        title()
                        Column(Modifier.weight(1f).verticalScroll(scroll),
                            horizontalAlignment = Alignment.CenterHorizontally) {
                            InspectorMove(move)
                            grip()
                            stage(Modifier.fillMaxWidth().height(stageHeight))
                            PhaseSelector(play)
                            Spacer(Modifier.height(10.dp))
                            tools()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InspectorMove(move: vn.autocube.cube.Move) {
    Text(stringResource(R.string.cube_inspector_title, move.toString(), faceName(move.face)),
        style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.secondary)
    Text(turnText(move), style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant)
}
