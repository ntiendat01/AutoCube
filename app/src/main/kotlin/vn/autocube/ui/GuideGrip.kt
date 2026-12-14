package vn.autocube.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import vn.autocube.R

/** Top and front always describe the user's grip, independent of camera orientation. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun GuideGrip(play: GuidePlayback, view: CubeView) {
    val colors = MaterialTheme.colorScheme
    val face = view.focusedFace()
    val label = when {
        !view.visible(play.step.move.face) -> stringResource(R.string.face_hidden)
        face != null -> stringResource(R.string.guide_view_face, faceName(face))
        view.yaw != 0f || view.pitch != 0f -> stringResource(R.string.guide_oblique)
        else -> null
    }
    Column(Modifier.widthIn(max = 460.dp).fillMaxWidth().heightIn(min = 42.dp).padding(vertical = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(R.string.guide_grip), Modifier.align(Alignment.CenterVertically),
                style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
            ColorLabel(stringResource(R.string.orientation_top, stringResource(ColorNames[0])),
                StickerColors[0], Modifier.align(Alignment.CenterVertically))
            ColorLabel(stringResource(R.string.orientation_front, stringResource(ColorNames[2])),
                StickerColors[2], Modifier.align(Alignment.CenterVertically))
        }
        if (label != null || play.after || play.playing) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)) {
                if (label != null) Text(label, style = MaterialTheme.typography.labelMedium, color = colors.secondary)
                if (play.after) Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Canvas(Modifier.size(10.dp)) {
                        drawCircle(Ink)
                        drawCircle(Mint, radius = size.width * .33f)
                    }
                    Text(stringResource(R.string.guide_changed_count, play.step.changedCount),
                        style = MaterialTheme.typography.labelMedium, color = colors.onSurface)
                } else if (play.playing) Text(stringResource(R.string.cube_playing),
                    style = MaterialTheme.typography.labelMedium, color = colors.secondary)
            }
        }
    }
}
