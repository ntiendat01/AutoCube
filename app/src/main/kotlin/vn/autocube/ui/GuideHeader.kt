package vn.autocube.ui

import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import vn.autocube.R

@Composable
internal fun StepTitle(step: GuideStep, modifier: Modifier = Modifier) {
    val title = when {
        !step.reference -> R.string.step
        step.index < step.current -> R.string.guide_review_step
        else -> R.string.guide_preview_step
    }
    Text(stringResource(title, step.index + 1, step.total),
        modifier.semantics { liveRegion = LiveRegionMode.Polite },
        color = if (step.reference) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
        style = MaterialTheme.typography.titleLarge)
}

@Composable
internal fun GuideHeader(play: GuidePlayback, onBack: () -> Unit) {
    val step = play.step
    val heading: @Composable (Modifier) -> Unit = { modifier ->
        Column(modifier) {
            StepTitle(step)
            if (step.reference) Text(stringResource(R.string.guide_confirmed_count, step.current),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    val back = stringResource(R.string.back)
    val title = stringResource(R.string.guide)
    BoxWithConstraints(Modifier.widthIn(max = 1100.dp).fillMaxWidth().semantics { paneTitle = title }) {
        val stacked = LocalDensity.current.fontScale > 1.3f || maxWidth < 340.dp
        Column(Modifier.padding(end = 12.dp, top = 4.dp, bottom = 4.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp).semantics { contentDescription = back }) {
                    val ink = MaterialTheme.colorScheme.secondary
                    Canvas(Modifier.size(24.dp)) {
                        val tip = center - Offset(3.dp.toPx(), 0f)
                        for (sign in listOf(-1, 1)) {
                            drawLine(ink, tip, tip + Offset(6.dp.toPx(), sign * 6.dp.toPx()),
                                2.25.dp.toPx(), StrokeCap.Round)
                        }
                    }
                }
                heading(Modifier.weight(1f))
                if (!stacked) PhaseSelector(play)
                SettingsAction()
            }
            if (stacked) Box(Modifier.align(Alignment.CenterHorizontally)) { PhaseSelector(play) }
        }
    }
}

@Composable
internal fun PhaseSelector(play: GuidePlayback) {
    val colors = MaterialTheme.colorScheme
    Row(Modifier.clip(CircleShape).background(colors.surfaceVariant).selectableGroup(),
        verticalAlignment = Alignment.CenterVertically) {
        for (after in listOf(false, true)) {
            val selected = !play.playing && play.after == after
            val description = if (after) stringResource(R.string.guide_after_description, play.step.changedCount)
                else stringResource(R.string.before_move)
            Box(Modifier.heightIn(min = 48.dp).widthIn(min = 60.dp)
                .selectable(selected, enabled = !play.playing, role = Role.Tab) { play.show(after) }
                .semantics { contentDescription = description }
                .padding(4.dp), contentAlignment = Alignment.Center) {
                Surface(shape = CircleShape,
                    color = if (selected) colors.secondary else androidx.compose.ui.graphics.Color.Transparent) {
                    Text(stringResource(if (after) R.string.guide_after else R.string.guide_before),
                        Modifier.padding(horizontal = 10.dp, vertical = 6.dp).clearAndSetSemantics {},
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) colors.onSecondary else colors.onSurfaceVariant)
                }
            }
        }
    }
}
