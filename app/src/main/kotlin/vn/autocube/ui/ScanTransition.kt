package vn.autocube.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import vn.autocube.R
import vn.autocube.cube.Cube
import vn.autocube.vision.BringForward
import vn.autocube.vision.ScanRotation

@Composable
fun rotationText(path: ScanRotation): String {
    val steps = path.turns.map {
        stringResource(when (it) {
            BringForward.Right -> R.string.bring_right
            BringForward.Left -> R.string.bring_left
            BringForward.Top -> R.string.bring_top
            BringForward.Bottom -> R.string.bring_bottom
        })
    }
    if (path.turns == listOf(BringForward.Top, BringForward.Top)) return stringResource(R.string.flip_over)
    return stringResource(R.string.rotate_sequence, steps.joinToString(" → "))
}

@Composable
fun ScanTransition(path: ScanRotation, onFinish: () -> Unit) {
    val position = remember(path) { Animatable(0f) }
    val reduced = reduceCubeMotion()
    val finish by rememberUpdatedState(onFinish)
    LaunchedEffect(path, reduced) {
        if (reduced) { position.snapTo(1f); return@LaunchedEffect }
        delay(180)
        path.turns.indices.forEach { step ->
            position.animateTo((step + 1f) / path.turns.size, tween(if (path.turns.size == 1) 900 else 680))
            delay(160)
        }
        delay(300)
        finish()
    }
    Surface(shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.primaryContainer) {
        Column(Modifier.fillMaxWidth().aspectRatio(1f).padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center) {
            Text(stringResource(R.string.rotate_whole), style = MaterialTheme.typography.titleLarge)
            CubeViewport(Cube.SOLVED, Modifier.fillMaxWidth(.85f).weight(1f), progress = position.value, rotation = path)
            TextButton(onClick = onFinish) {
                Text(stringResource(if (reduced) R.string.scan_static_continue else R.string.skip_rotation), color = MaterialTheme.colorScheme.secondary)
            }
        }
    }
    Text(rotationText(path), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
}
