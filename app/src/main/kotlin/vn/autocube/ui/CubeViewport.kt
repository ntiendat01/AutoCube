package vn.autocube.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import vn.autocube.R
import vn.autocube.cube.*
import vn.autocube.vision.ScanRotation
import kotlin.math.PI

@Composable
internal fun CubeViewport(
    cube: Cube, modifier: Modifier = Modifier, move: Move? = null,
    progress: Float = 0f, compact: Boolean = false, rotation: ScanRotation? = null,
    view: CubeView = CubeView(), showArrow: Boolean = false, fillStage: Boolean = false,
    previous: Cube? = null
) {
    val palette = StickerColors
    val mesh = remember(cube, palette, move?.face, rotation != null, previous) {
        cubeMesh(cube, palette, move?.face, rotation != null, previous)
    }
    val arc = remember(move, showArrow) { if (showArrow && move != null) TurnArc.points(move) else null }
    val description = stringResource(if (rotation == null) R.string.cube_description else R.string.rotate_whole)
    val projection = remember(view) { CubeProjection(view) }
    val stage = MaterialTheme.colorScheme.primaryContainer
    val bounds = if (fillStage) modifier.fillMaxSize() else
        modifier.widthIn(max = 374.dp).fillMaxWidth().aspectRatio(if (compact) 1.7f else 1.1f)
    Canvas(bounds.clip(RoundedCornerShape(24.dp)).semantics { contentDescription = description }) {
        val scale = size.minDimension * .175f
        val origin = Offset(center.x, center.y - size.minDimension * .021f)
        fun project(v: Point): Offset {
            val (x,y) = projection.project(v)
            return origin + Offset(x,y) * scale
        }
        if (size.minDimension > 64.dp.toPx()) studio(stage, origin, scale * view.zoom)
        val grip = rotation?.let { scanTransform(it, progress) }
        val axis = move?.let { Geometry.normal(it.face).point() }
        val angle = move?.let { -(if (it.turns == 3) -1 else it.turns) * PI.toFloat()/2 * progress } ?: 0f
        val facets = mesh.mapNotNull { original ->
            if (original.sticker == null && (progress <= 0f || progress >= 1f)) return@mapNotNull null
            val facet = when {
                grip != null -> original.transform(grip)
                original.layer && angle != 0f -> original.transform { it.rotate(requireNotNull(axis),angle) }
                else -> original
            }
            facet.takeIf { it.normal.dot(projection.camera) > it.normal.dot(it.center) + .001f }
        }
        facets.sortedBy { it.center.dot(projection.forward) }.forEach { facet ->
            drawTile(facet, facet.corners.map(::project), scale * view.zoom, projection.light(facet.normal))
        }
        if (arc != null && move != null && view.visible(move.face)) {
            drawTurnArrow(arc.map(::project), scale * view.zoom)
        }
    }
}

private fun DrawScope.studio(stage: Color, origin: Offset, scale: Float) {
    drawRect(Brush.radialGradient(listOf(stage.copy(alpha = .78f), Color.Transparent),
        origin, size.minDimension * .67f))
    val floor = origin.y + scale * 2.52f
    for (i in 14 downTo 1) {
        val spread = i / 14f
        val width = scale * (1.45f + spread * 3.1f)
        val height = scale * (.13f + spread * .48f)
        drawOval(Color.Black.copy(alpha = .017f), Offset(origin.x - width/2, floor - height/2), Size(width,height))
    }
}

private fun scanTransform(path: ScanRotation, progress: Float): (Point) -> Point {
    val step = progress.coerceIn(0f,1f) * path.turns.size
    val index = step.toInt()
    val pose = path.poses[index]
    val right = pose.up.cross(pose.front).point()
    val up = pose.up.point()
    val front = pose.front.point()
    val spin = path.turns.getOrNull(index)?.axis?.point()
    val radians = (step - index) * PI.toFloat()/2
    return { point ->
        val oriented = Point(point.dot(right), point.dot(up), point.dot(front))
        if (spin == null) oriented else oriented.rotate(spin, radians)
    }
}
