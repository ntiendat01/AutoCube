package vn.autocube.ui

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import vn.autocube.R
import vn.autocube.cube.*

@Composable
internal fun InteractiveCube(
    play: GuidePlayback, compact: Boolean, enabled: Boolean, replay: () -> Unit, select: (Int) -> Unit
) {
    val step = play.step
    val move = step.move
    val initial = remember(move.face) { CubeView.initial(move.face) }
    var yaw by rememberSaveable(step) { mutableFloatStateOf(initial.yaw) }
    var pitch by rememberSaveable(step) { mutableFloatStateOf(initial.pitch) }
    var zoom by rememberSaveable(step) { mutableFloatStateOf(initial.zoom) }
    var expanded by rememberSaveable { mutableStateOf(false) }
    val reduced = reduceCubeMotion()
    val view = CubeView(yaw, pitch, zoom)
    val scope = key(step) { rememberCoroutineScope() }
    var motion by remember(step) { mutableStateOf<Job?>(null) }
    fun update(next: CubeView) {
        yaw = next.yaw
        pitch = next.pitch
        zoom = next.zoom
    }
    fun change(next: CubeView) {
        motion?.cancel()
        if (reduced) { update(next); return }
        motion = scope.launch {
            animate(0f, 1f, animationSpec = tween(280)) { fraction, _ -> update(view.toward(next, fraction)) }
        }
    }
    val stage: @Composable (Modifier) -> Unit = { bounds ->
        CubeStage(play, view, bounds, ::change) { dx, dy, scale ->
            motion?.cancel()
            update(CubeView(yaw,pitch,zoom).orbit(dx,dy,scale))
        }
    }
    val grip: @Composable () -> Unit = { GuideGrip(play, view) }
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        val ratio = if (compact) 2.22f else 1.36f
        val bounds = Modifier.widthIn(max = 460.dp).fillMaxWidth().aspectRatio(ratio)
        grip()
        if (expanded) Spacer(bounds) else stage(bounds)
        CubeControls(step.before, move.face, view, ::change) { if (enabled) expanded = true }
    }
    if (expanded) CubeInspector(play, replay, select, { expanded = false }, stage, grip) {
        CubeControls(step.before, move.face, view, ::change)
    }
}

@Composable
private fun CubeStage(
    play: GuidePlayback, view: CubeView, modifier: Modifier,
    change: (CubeView) -> Unit, drag: (Float, Float, Float) -> Unit
) {
    val step = play.step
    val move = step.move
    val onDrag by rememberUpdatedState(drag)
    val density = LocalDensity.current.density
    val phase = when {
        play.playing -> stringResource(R.string.cube_playing)
        play.after -> stringResource(R.string.guide_after_description, step.changedCount)
        else -> stringResource(R.string.before_move)
    }
    val description = stringResource(R.string.guide_description,
        stringResource(R.string.interactive_cube, faceName(move.face)), turnText(move), phase)
    val viewLabel = stringResource(if (view == CubeView()) R.string.view_standard_state else R.string.view_changed_state)
    val viewState = stringResource(R.string.view_state, viewLabel, (view.zoom * 100).toInt())
    val reset = stringResource(R.string.view_reset)
    val focus = stringResource(R.string.view_focus, faceName(move.face))
    val zoomIn = stringResource(R.string.view_zoom_in)
    val zoomOut = stringResource(R.string.view_zoom_out)
    CubeViewport(if (play.after) step.after else step.before, move = move.takeUnless { play.after },
        previous = step.before.takeIf { play.after }, progress = play.progress, view = view,
        showArrow = !play.after, fillStage = true,
        modifier = modifier.pointerInput(density) {
            detectTransformGestures { _, pan, scale, _ -> onDrag(pan.x / density,pan.y / density,scale) }
        }.clearAndSetSemantics {
            contentDescription = description
            stateDescription = viewState
            customActions = listOf(
                CustomAccessibilityAction(focus) { change(CubeView.facing(move.face)); true },
                CustomAccessibilityAction(reset) { change(CubeView()); true },
                CustomAccessibilityAction(zoomIn) { change(view.orbit(0f,0f,1.15f)); true },
                CustomAccessibilityAction(zoomOut) { change(view.orbit(0f,0f,1f/1.15f)); true }
            )
        })
}

@Composable
internal fun CubeControls(
    cube: Cube, face: Face, view: CubeView, change: (CubeView) -> Unit, expand: (() -> Unit)? = null
) {
    val reset = stringResource(R.string.view_reset)
    val expandLabel = stringResource(R.string.expand_cube)
    val showReference = view.yaw != 0f || view.pitch != 0f
    val colors = MaterialTheme.colorScheme
    Column(Modifier.widthIn(max = 440.dp).fillMaxWidth()) {
        Surface(shape = MaterialTheme.shapes.extraLarge, color = colors.surfaceContainer,
            tonalElevation = 1.dp, shadowElevation = 2.dp) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                ZoomIcon(false, view.zoom > .75f) { change(view.orbit(0f,0f,1f/1.15f)) }
                ZoomIcon(true, view.zoom < 1.65f) { change(view.orbit(0f,0f,1.15f)) }
                FilledTonalButton(onClick = { change(CubeView.facing(face)) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 5.dp)) {
                    Text(stringResource(R.string.view_face_short), style = MaterialTheme.typography.labelLarge,
                        textAlign = TextAlign.Center)
                }
                IconButton(onClick = { change(CubeView()) }, enabled = view != CubeView(),
                    modifier = Modifier.size(48.dp).semantics { contentDescription = reset }) {
                    if (showReference) Box(Modifier.size(48.dp).clearAndSetSemantics {}) {
                        CubeViewport(cube, Modifier.size(43.dp).align(Alignment.Center))
                        ResetIcon(Modifier.align(Alignment.BottomEnd).padding(6.dp).size(18.dp), badge = true)
                    } else ResetIcon(Modifier.size(26.dp))
                }
                if (expand != null) IconButton(onClick = expand,
                    modifier = Modifier.size(48.dp).semantics { contentDescription = expandLabel }) {
                    Canvas(Modifier.size(21.dp)) {
                        for (x in listOf(-1,1)) for (y in listOf(-1,1)) {
                            val corner = center + Offset(x * size.width, y * size.height) * .42f
                            for (leg in listOf(Offset(x * 6.dp.toPx(),0f), Offset(0f,y * 6.dp.toPx()))) {
                                drawLine(colors.secondary, corner, corner-leg, 2.dp.toPx(), StrokeCap.Round)
                            }
                        }
                    }
                }
            }
        }

    }
}

@Composable
private fun ResetIcon(modifier: Modifier, badge: Boolean = false) {
    val ink = LocalContentColor.current
    val background = MaterialTheme.colorScheme.secondaryContainer
    Canvas(modifier) {
        if (badge) drawCircle(background)
        val radius = size.minDimension * .30f
        val stroke = radius * .28f
        val tip = center - Offset(0f, radius)
        drawArc(ink, -90f, 290f, false, center - Offset(radius, radius), Size(2 * radius, 2 * radius),
            style = Stroke(stroke, cap = StrokeCap.Round))
        for (sign in listOf(-1, 1)) {
            drawLine(ink, tip, tip + Offset(.42f, sign * .42f) * radius, stroke, StrokeCap.Round)
        }
    }
}

@Composable
private fun ZoomIcon(increase: Boolean, enabled: Boolean, click: () -> Unit) {
    val label = stringResource(if (increase) R.string.view_zoom_in else R.string.view_zoom_out)
    IconButton(onClick = click, enabled = enabled, modifier = Modifier.size(48.dp).semantics {
        contentDescription = label
    }) {
        Text(stringResource(if (increase) R.string.plus_symbol else R.string.minus_symbol),
            Modifier.clearAndSetSemantics {}, style = MaterialTheme.typography.titleLarge)
    }
}
