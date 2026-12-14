package vn.autocube.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import vn.autocube.R
import vn.autocube.cube.Move

/** Same camera and replay as Guide. Only the Guide footer can commit a step. */
@Composable
internal fun CubeInspector(
    move: Move, progress: Float, canReplay: Boolean, replay: () -> Unit, close: () -> Unit,
    stage: @Composable (Modifier) -> Unit, controls: @Composable () -> Unit
) {
    Dialog(onDismissRequest = close, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            BoxWithConstraints(Modifier.safeDrawingPadding().padding(12.dp)) {
                val tools: @Composable () -> Unit = {
                    Column(Modifier.widthIn(max = 460.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        controls()
                        Orientation()
                        PrimaryAction(stringResource(R.string.replay), canReplay, replay)
                    }
                }
                val title: @Composable () -> Unit = {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(R.string.cube_inspector_title, move.toString(), faceName(move.face)),
                                style = MaterialTheme.typography.titleLarge)
                            Text(stringResource(when {
                                progress == 0f -> R.string.before_move
                                progress == 1f -> R.string.after_move
                                else -> R.string.cube_playing
                            }), style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        TextButton(onClick = close, modifier = Modifier.heightIn(min = 48.dp),
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.secondary)) {
                            Text(stringResource(R.string.close))
                        }
                    }
                }
                if (maxWidth > maxHeight && maxWidth >= 540.dp) {
                    val panelWidth = (maxWidth * .43f).coerceIn(240.dp,380.dp)
                    Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        stage(Modifier.weight(1f).fillMaxHeight())
                        Column(Modifier.width(panelWidth)
                            .verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            title()
                            tools()
                        }
                    }
                } else {
                    val stageHeight = (maxHeight - 245.dp).coerceAtLeast(maxWidth)
                    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        title()
                        stage(Modifier.fillMaxWidth().height(stageHeight))
                        tools()
                    }
                }
            }
        }
    }
}
