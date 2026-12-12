package vn.autocube.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import vn.autocube.*
import vn.autocube.R
import vn.autocube.cube.ColorScheme
import vn.autocube.cube.CubeColor
import vn.autocube.cube.Face

class CubePalette(scheme: ColorScheme) {
    val colors = Face.entries.map { physicalColors[scheme[it].ordinal] }
    val names = Face.entries.map { physicalNames[scheme[it].ordinal] }
}

val LocalCubePalette = staticCompositionLocalOf { CubePalette(ColorScheme()) }
val StickerColors @Composable get() = LocalCubePalette.current.colors
val ColorNames @Composable get() = LocalCubePalette.current.names

@Composable
fun GripControl(state: AppState, vm: AppViewModel) {
    Orientation()
    if (state.draft != emptyDraft() || state.samples.any { it != null }) return
    var open by remember { mutableStateOf(false) }
    SecondaryAction(stringResource(R.string.change_grip)) { open = true }
    if (!open) return
    var top by remember { mutableStateOf(state.scheme.top) }
    var front by remember { mutableStateOf(state.scheme.front) }
    AlertDialog(
        onDismissRequest = { open = false },
        title = { Text(stringResource(R.string.change_grip)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.choose_top))
                GripColors(CubeColor.entries, top) { color ->
                    top = color
                    if (front.ordinal % 3 == top.ordinal % 3) {
                        front = CubeColor.entries.first { it.ordinal % 3 != top.ordinal % 3 }
                    }
                }
                Text(stringResource(R.string.choose_front))
                GripColors(CubeColor.entries.filter { it.ordinal % 3 != top.ordinal % 3 }, front) { front = it }
            }
        },
        confirmButton = {
            TextButton(onClick = { vm.setGrip(ColorScheme(top, front)); open = false }) {
                Text(stringResource(R.string.done), color = MaterialTheme.colorScheme.secondary)
            }
        },
        dismissButton = {
            TextButton(onClick = { open = false }) {
                Text(stringResource(R.string.cancel), color = MaterialTheme.colorScheme.secondary)
            }
        }
    )
}

@Composable
private fun GripColors(options: List<CubeColor>, selected: CubeColor, choose: (CubeColor) -> Unit) {
    options.chunked(2).forEach { pair ->
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            pair.forEach { color ->
                FilterChip(
                    selected = color == selected, onClick = { choose(color) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    label = {
                        val name = stringResource(physicalNames[color.ordinal])
                        ColorLabel(if (color == selected) stringResource(R.string.selected_color, name) else name,
                            physicalColors[color.ordinal])
                    }
                )
            }
        }
    }
}
