package vn.autocube.ui

import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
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
import vn.autocube.R
import vn.autocube.cube.*

@Composable
internal fun InteractiveCube(cube: Cube, move: Move, progress: Float, compact: Boolean) {
    val initial = remember(move.face) { CubeView.initial(move.face) }
    var yaw by rememberSaveable(move.face) { mutableFloatStateOf(initial.yaw) }
    var pitch by rememberSaveable(move.face) { mutableFloatStateOf(initial.pitch) }
    var zoom by rememberSaveable(move.face) { mutableFloatStateOf(initial.zoom) }
    val view = CubeView(yaw,pitch,zoom)
    val current by rememberUpdatedState(view)
    fun change(next: CubeView) { yaw=next.yaw; pitch=next.pitch; zoom=next.zoom }
    val reset = stringResource(R.string.view_reset)
    val focus = stringResource(R.string.view_focus, faceName(move.face))
    val zoomIn = stringResource(R.string.view_zoom_in)
    val zoomOut = stringResource(R.string.view_zoom_out)
    val description = stringResource(R.string.interactive_cube, faceName(move.face))
    val viewLabel = stringResource(if (view == CubeView()) R.string.view_standard_state else R.string.view_changed_state)
    val viewState = stringResource(R.string.view_state,viewLabel,(view.zoom*100).toInt())
    val reference = stringResource(R.string.reference_orientation)
    val density = LocalDensity.current.density
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopEnd) {
        CubeViewport(cube, move = move, progress = progress, compact = compact,
            view = view, showArrow = true, controlsInset = true,
            modifier = Modifier.pointerInput(density) {
                detectTransformGestures { _,pan,scale,_ -> change(current.orbit(pan.x/density,pan.y/density,scale)) }
            }.clearAndSetSemantics {
                contentDescription = description
                stateDescription = viewState
                customActions = listOf(
                    CustomAccessibilityAction(focus) { change(CubeView.facing(move.face)); true },
                    CustomAccessibilityAction(reset) { change(CubeView()); true },
                    CustomAccessibilityAction(zoomIn) { change(current.orbit(0f,0f,1.15f)); true },
                    CustomAccessibilityAction(zoomOut) { change(current.orbit(0f,0f,1f/1.15f)); true }
                )
            })
        if (view != CubeView()) {
            Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.padding(4.dp).clearAndSetSemantics { contentDescription = reference }) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CubeViewport(cube, Modifier.size(60.dp))
                    Text(stringResource(R.string.reference_short), style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(bottom = 4.dp))
                }
            }
        }
        Surface(modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
            shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface.copy(alpha = .96f)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        ViewIcon(stringResource(R.string.minus_symbol), zoomOut, zoom > .75f) { change(view.orbit(0f,0f,1f/1.15f)) }
        ViewIcon(stringResource(R.string.plus_symbol), zoomIn, zoom < 1.65f) { change(view.orbit(0f,0f,1.15f)) }
        OutlinedButton(onClick = { change(CubeView.facing(move.face)) },
            modifier = Modifier.weight(1f).heightIn(min = 48.dp), contentPadding = PaddingValues(horizontal = 8.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.secondary)) {
            Text(stringResource(R.string.view_face_short))
        }
        ViewIcon(stringResource(R.string.reset_symbol), reset, view != CubeView()) { change(CubeView()) }
    }
        }
    }
    if (!view.visible(move.face)) Text(stringResource(R.string.face_hidden),
        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun ViewIcon(symbol: String, label: String, enabled: Boolean, click: () -> Unit) {
    OutlinedButton(onClick = click, enabled = enabled, modifier = Modifier.size(48.dp).semantics { contentDescription = label },
        contentPadding = PaddingValues(0.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.secondary)) {
        Text(symbol, style = MaterialTheme.typography.titleLarge, modifier = Modifier.clearAndSetSemantics {})
    }
}
