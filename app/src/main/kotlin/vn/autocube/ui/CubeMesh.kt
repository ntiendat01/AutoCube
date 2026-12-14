package vn.autocube.ui

import androidx.compose.ui.graphics.Color
import vn.autocube.cube.*

/** Shell and sticker share one depth key, even when the face is almost edge-on. */
internal data class Facet(
    val corners: List<Point>, val normal: Point, val center: Point,
    val sticker: Color?, val layer: Boolean, val changed: Boolean
) {
    fun transform(turn: (Point) -> Point) = copy(
        corners = corners.map(turn), center = turn(center), normal = turn(normal)
    )
}

internal fun cubeMesh(cube: Cube, palette: List<Color>, face: Face?, centersOnly: Boolean,
                      previous: Cube? = null): List<Facet> = buildList {
    val axis = face?.let(Geometry::normal)
    for (x in -1..1) for (y in -1..1) for (z in -1..1) {
        val position = Vec(x,y,z)
        val layer = axis != null && position.dot(axis) == 1
        for (side in Face.entries) {
            val normal = Geometry.normal(side)
            val exterior = position.dot(normal) == 1
            // Only the two surfaces on the moving seam can expose bare plastic.
            if (!exterior && (axis == null || layer == ((position + normal).dot(axis) == 1))) continue
            val right = Geometry.right(side).point() * .5f
            val up = Geometry.up(side).point() * .5f
            val center = position.point() + normal.point() * .5f
            val corners = listOf(center + right + up, center + right + up * -1f,
                center + right * -1f + up * -1f, center + right * -1f + up)
            val index = if (exterior) Geometry.stickers.indexOf(Sticker(position, normal)) else -1
            val color = if (!exterior) null else {
                when {
                    !centersOnly -> palette[Face.valueOf(cube.facelets[index].toString()).ordinal]
                    index % 9 == 4 -> palette[side.ordinal]
                    else -> Color(0xFF98ACAE)
                }
            }
            val changed = previous != null && exterior && previous.facelets[index] != cube.facelets[index]
            add(Facet(corners, normal.point(), center, color, layer, changed))
        }
    }
}
