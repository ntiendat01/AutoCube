package vn.autocube.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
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

private data class Point(val x: Float, val y: Float, val z: Float) {
    operator fun plus(o: Point) = Point(x + o.x, y + o.y, z + o.z)
    operator fun times(n: Float) = Point(x * n, y * n, z * n)
    fun dot(o: Point) = x * o.x + y * o.y + z * o.z
    fun cross(o: Point) = Point(y * o.z - z * o.y, z * o.x - x * o.z, x * o.y - y * o.x)
    fun rotate(axis: Point, angle: Float) = this * cos(angle) + axis.cross(this) * sin(angle) + axis * (dot(axis) * (1 - cos(angle)))
}
private fun Vec.point() = Point(x.toFloat(), y.toFloat(), z.toFloat())
private data class Facet(val corners: List<Point>, val normal: Point, val color: Color, val sticker: Boolean, val active: Boolean)

/** Cubelet shells + inset stickers share the domain move transform. Lighting never changes color identity. */
@Composable
fun CubeViewport(cube: Cube, modifier: Modifier = Modifier, move: Move? = null, progress: Float = 0f, compact: Boolean = false,
                 rotation: ScanRotation? = null) {
    val palette = StickerColors
    val description = stringResource(if (rotation == null) R.string.cube_description else R.string.rotate_whole)
    val stage = MaterialTheme.colorScheme.primaryContainer
    Canvas(modifier.widthIn(max = 374.dp).fillMaxWidth().aspectRatio(if (compact) 1.7f else 1.1f)
        .background(Brush.radialGradient(listOf(stage.copy(alpha = .45f), stage.copy(alpha = .04f))), RoundedCornerShape(32.dp))
        .semantics { contentDescription = description }) {
        val camera = Point(4f, 3f, 6f)
        val forward = camera * (1f / sqrt(camera.dot(camera)))
        fun project(v: Point): Offset {
            val perspective = 12f / (12f - v.dot(forward))
            val scale = size.minDimension * .167f * perspective
            return Offset(size.width / 2 + (v.x * .832f - v.z * .555f) * scale,
                size.height * .46f + (-v.y * .923f + (v.x * .555f + v.z * .832f) * .384f) * scale)
        }
        // Layered translucent ellipses provide a soft contact shadow without bitmap blur.
        for (i in 12 downTo 1) {
            val spread = i / 12f
            val width = size.width * (.24f + spread * .40f)
            val height = size.height * (.022f + spread * .09f)
            drawOval(Ink.copy(alpha = .012f), Offset((size.width - width) / 2, size.height * .85f - height / 2), Size(width, height))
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
        val facets = ArrayList<Facet>()
        for (x in -1..1) for (y in -1..1) for (z in -1..1) {
            val position = Vec(x, y, z)
            val active = move != null && position.dot(Geometry.normal(move.face)) == 1
            fun rotated(p: Point) = grip?.invoke(p) ?: if (active) p.rotate(axis!!, angle) else p
            for (face in Face.entries) {
                val normal = Geometry.normal(face)
                val right = Geometry.right(face).point()
                val up = Geometry.up(face).point()
                fun corners(depth: Float, half: Float): List<Point> {
                    val center = position.point() + normal.point() * depth
                    return listOf(center + right * half + up * half, center + right * half + up * -half,
                        center + right * -half + up * -half, center + right * -half + up * half).map(::rotated)
                }
                facets += Facet(corners(.485f, .485f), rotated(normal.point()), Color(0xFF172C30), false, false)
                if (position.dot(normal) == 1) {
                    val index = Geometry.stickers.indexOf(Sticker(position, normal))
                    val color = when {
                        grip == null -> palette[Face.valueOf(cube.facelets[index].toString()).ordinal]
                        index % 9 == 4 -> palette[face.ordinal]
                        else -> Color(0xFF98ACAE)
                    }
                    facets += Facet(corners(.497f, .425f), rotated(normal.point()), color, true, active)
                }
            }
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
    }
}
