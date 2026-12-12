package vn.autocube.ui

import androidx.compose.foundation.Canvas
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import vn.autocube.R
import vn.autocube.cube.*
import vn.autocube.vision.ScanRotation
import kotlin.math.*

/** Cubelet shells + inset stickers share the domain move transform. Lighting never changes color identity. */
@Composable
internal fun CubeViewport(cube: Cube, modifier: Modifier = Modifier, move: Move? = null, progress: Float = 0f, compact: Boolean = false,
                 rotation: ScanRotation? = null,
                 view: CubeView = CubeView(), showArrow: Boolean = false, controlsInset: Boolean = false) {
    val palette = StickerColors
    val mesh = remember(cube,palette,move?.face,rotation != null) { cubeMesh(cube,palette,move?.face,rotation != null) }
    val description = stringResource(if (rotation == null) R.string.cube_description else R.string.rotate_whole)
    val projection = remember(view) { CubeProjection(view) }
    val stage = MaterialTheme.colorScheme.primaryContainer
    Canvas(modifier.widthIn(max = 374.dp).fillMaxWidth().aspectRatio(if (compact) 1.7f else 1.1f)
        .clip(RoundedCornerShape(32.dp)).background(Brush.radialGradient(listOf(stage.copy(alpha = .45f), stage.copy(alpha = .04f))), RoundedCornerShape(32.dp))
        .semantics { contentDescription = description }) {
        val camera = projection.camera
        val forward = projection.forward
        fun project(v: Point): Offset {
            val (x,y) = projection.project(v)
            val scale = size.minDimension*(if (controlsInset) .16f else .167f)
            return Offset(size.width/2+x*scale,size.height*(if (controlsInset) .34f else .46f)+y*scale)
        }
        // Layered translucent ellipses provide a soft contact shadow without bitmap blur.
        for (i in 12 downTo 1) {
            val spread = i / 12f
            val width = size.width * (.24f + spread * .40f)
            val height = size.height * (.022f + spread * .09f)
            drawOval(Ink.copy(alpha = .012f), Offset((size.width - width) / 2, size.height * (if (controlsInset) .73f else .85f) - height / 2), Size(width, height))
        }
        val axis = move?.let { Geometry.normal(it.face).point() }
        val angle = move?.let { -(if (it.turns == 3) -1 else it.turns) * PI.toFloat() / 2 * progress } ?: 0f
        val grip = rotation?.let { path ->
            val step = (progress * path.turns.size).coerceIn(0f, path.turns.size.toFloat())
            val index = step.toInt()
            val pose = path.poses[index]
            val right = pose.up.cross(pose.front).point()
            val up = pose.up.point()
            val front = pose.front.point()
            val spin = path.turns.getOrNull(index)?.axis?.point()
            val radians = (step - index) * PI.toFloat() / 2
            fun transform(p: Point): Point {
                val oriented = Point(p.dot(right), p.dot(up), p.dot(front))
                return if (spin == null) oriented else oriented.rotate(spin, radians)
            }
            ::transform
        }
        val facets = if (grip == null && angle == 0f) mesh else mesh.map { facet ->
            fun transform(point: Point) = grip?.invoke(point) ?: if (facet.layer) point.rotate(axis!!,angle) else point
            facet.copy(corners = facet.corners.map(::transform),normal = transform(facet.normal))
        }
        fun rounded(points: List<Offset>, fraction: Float): Path = Path().apply {
            points.forEachIndexed { i, current ->
                val previous = points[(i + 3) % 4]; val next = points[(i + 1) % 4]
                val enter = current + (previous - current) * fraction
                val leave = current + (next - current) * fraction
                if (i == 0) moveTo(enter.x, enter.y) else lineTo(enter.x, enter.y)
                quadraticTo(current.x, current.y, leave.x, leave.y)
            }
            close()
        }
        facets.filter { it.normal.dot(camera) > .01f }
            .sortedBy { p -> p.corners.sumOf { it.dot(forward).toDouble() } }.forEach { facet ->
                val points = facet.corners.map(::project)
                val path = rounded(points, if (facet.sticker) .14f else .07f)
                val light = (.84f + .16f * facet.normal.y.coerceAtLeast(0f) - .10f * facet.normal.x.coerceAtLeast(0f)).coerceIn(.7f, 1f)
                val shade = Color(facet.color.red * light, facet.color.green * light, facet.color.blue * light)
                if (facet.sticker) {
                    drawPath(path, Brush.linearGradient(listOf(lerp(shade, Color.White, .09f), shade), points[0], points[2]))
                    drawPath(path, Color.White.copy(alpha = .17f), style = Stroke(.7.dp.toPx()))
                } else drawPath(path, shade)
                if (facet.active) drawPath(path, Mint, style = Stroke(1.8.dp.toPx()))
            }
        if (showArrow && move != null && view.visible(move.face)) {
            val points = TurnArc.points(move).map(::project)
            val arrow = Path().apply {
                moveTo(points[0].x,points[0].y)
                points.drop(1).forEach { lineTo(it.x,it.y) }
            }
            drawPath(arrow,Ink,style=Stroke(7.dp.toPx(),cap=StrokeCap.Round))
            drawPath(arrow,Mint,style=Stroke(3.5.dp.toPx(),cap=StrokeCap.Round))
            val tip = points.last()
            val delta = tip-points[points.lastIndex-2]
            val unit = delta / delta.getDistance().coerceAtLeast(.01f)
            val side = Offset(-unit.y,unit.x)
            val head = Path().apply {
                moveTo(tip.x,tip.y)
                val left = tip-unit*13.dp.toPx()+side*7.dp.toPx()
                val right = tip-unit*13.dp.toPx()-side*7.dp.toPx()
                lineTo(left.x,left.y); lineTo(right.x,right.y); close()
            }
            drawPath(head,Mint)
            drawPath(head,Ink,style=Stroke(1.dp.toPx()))
        }
    }
}
