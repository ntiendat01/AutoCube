package vn.autocube.ui

import android.animation.ValueAnimator
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import vn.autocube.ExperienceOptions
import vn.autocube.R
import kotlin.math.cos
import kotlin.math.sin

internal val LocalExperience = staticCompositionLocalOf { ExperienceOptions() }
internal val LocalExperienceChange = staticCompositionLocalOf<(ExperienceOptions) -> Unit> { {} }

@Composable
internal fun reduceCubeMotion() = LocalExperience.current.reducedMotion || !ValueAnimator.areAnimatorsEnabled()

@Composable
internal fun CommitFeedback(tick: Long) {
    val feedback = LocalHapticFeedback.current
    val enabled = LocalExperience.current.haptics
    // The counter is transient. Merely restoring a checkpoint never generates feedback.
    var handled by remember { mutableLongStateOf(tick) }
    LaunchedEffect(tick) {
        if (tick > handled && enabled) feedback.performHapticFeedback(HapticFeedbackType.LongPress)
        handled = tick
    }
}

@Composable
fun SettingsAction() {
    var open by rememberSaveable { mutableStateOf(false) }
    val label = stringResource(R.string.experience_settings)
    IconButton(onClick = { open = true }, modifier = Modifier.size(48.dp).semantics { contentDescription = label }) {
        val ink = MaterialTheme.colorScheme.secondary
        Canvas(Modifier.size(24.dp)) {
            drawCircle(ink, radius = size.width * .27f, style = Stroke(2.dp.toPx()))
            drawCircle(ink, radius = size.width * .09f)
            for (i in 0..7) {
                val angle = i * Math.PI.toFloat() / 4f
                val unit = Offset(cos(angle), sin(angle))
                drawLine(ink, center + unit * size.width * .29f,
                    center + unit * size.width * .43f, 3.dp.toPx())
            }
        }
    }
    if (open) {
        val options = LocalExperience.current
        val change = LocalExperienceChange.current
        AlertDialog(onDismissRequest = { open = false }, containerColor = MaterialTheme.colorScheme.surfaceContainer,
            title = { Text(label) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    PreferenceToggle(stringResource(R.string.experience_haptics),
                        stringResource(R.string.experience_haptics_help), options.haptics) { change(options.copy(haptics = it)) }
                    PreferenceToggle(stringResource(R.string.experience_motion),
                        stringResource(R.string.experience_motion_help), options.reducedMotion) { change(options.copy(reducedMotion = it)) }
                    PreferenceToggle(stringResource(R.string.experience_slow),
                        stringResource(R.string.experience_slow_help), options.slow) { change(options.copy(slow = it)) }
                }
            },
            confirmButton = {
                TextButton(onClick = { open = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.secondary)) {
                    Text(stringResource(R.string.close))
                }
            })
    }
}

@Composable
private fun PreferenceToggle(label: String, help: String, checked: Boolean, update: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).toggleable(checked, role = Role.Switch, onValueChange = update)
        .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.titleMedium)
            Text(help, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked, onCheckedChange = null)
    }
}
