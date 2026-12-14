package vn.autocube.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import vn.autocube.R

@Composable
internal fun StepArrow(step: GuideStep, delta: Int, select: (Int) -> Unit) {
    val target = step.index + delta
    val available = target in 0 until step.total
    val label = if (available) stringResource(R.string.guide_go_step, target + 1)
        else stringResource(if (delta < 0) R.string.earlier_step else R.string.later_step)
    IconButton(onClick = { select(target) }, enabled = available,
        modifier = Modifier.size(48.dp).semantics { contentDescription = label }) {
        val ink = LocalContentColor.current
        Canvas(Modifier.size(24.dp)) {
            val tip = center + Offset(delta * 3.dp.toPx(), 0f)
            for (sign in listOf(-1, 1)) {
                drawLine(ink, tip, tip + Offset(-delta * 6.dp.toPx(), sign * 6.dp.toPx()),
                    2.25.dp.toPx(), StrokeCap.Round)
            }
        }
    }
}

@Composable
internal fun GuideFooter(
    play: GuidePlayback, busy: Boolean, replay: () -> Unit, select: (Int) -> Unit,
    confirm: () -> Unit, recover: () -> Unit
) {
    val step = play.step
    val replayLabel = stringResource(R.string.replay)
    Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 4.dp) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            if (busy) LinearProgressIndicator(Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.secondary)
            Row(Modifier.widthIn(max = 640.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically) {
                if (step.reference) StepArrow(step, -1, select)
                OutlinedButton(onClick = replay, enabled = !play.playing && !busy,
                    modifier = Modifier.weight(1f).heightIn(min = 58.dp).semantics { contentDescription = replayLabel },
                    contentPadding = PaddingValues(horizontal = 6.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.secondary)) {
                    Text(stringResource(R.string.replay_short), Modifier.clearAndSetSemantics {},
                        style = MaterialTheme.typography.bodyMedium)
                }
                Box(Modifier.weight(1.25f)) {
                    if (step.reference) Button(onClick = { select(step.current) }, enabled = !busy,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 58.dp),
                        shape = MaterialTheme.shapes.large, contentPadding = PaddingValues(6.dp)) {
                        Text(stringResource(R.string.guide_return_step, step.current + 1))
                    } else PrimaryAction(stringResource(R.string.confirm_move), !busy && !play.playing, confirm)
                }
                if (step.reference) StepArrow(step, 1, select)
            }
            if (!step.reference) SecondaryAction(stringResource(R.string.mismatch), !busy, recover)
        }
    }
}
