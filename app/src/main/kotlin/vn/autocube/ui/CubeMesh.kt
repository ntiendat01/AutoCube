package vn.autocube.ui

import androidx.compose.ui.graphics.Color
import vn.autocube.cube.*

internal data class Facet(
    val corners: List<Point>, val normal: Point, val color: Color,
    val sticker: Boolean, val layer: Boolean
) {
    val active get() = sticker && layer
}

/** Neutral mesh is cached across camera movement and animation frames. */
internal fun cubeMesh(cube: Cube, palette: List<Color>, face: Face?, centersOnly: Boolean): List<Facet> = buildList {
    for (x in -1..1) for (y in -1..1) for (z in -1..1) {
        val position = Vec(x,y,z)
        val active = face != null && position.dot(Geometry.normal(face)) == 1
        for (side in Face.entries) {
            val normal = Geometry.normal(side)
            val right = Geometry.right(side).point()
            val up = Geometry.up(side).point()
            fun corners(depth: Float,half: Float): List<Point> {
                val center = position.point()+normal.point()*depth
                return listOf(center+right*half+up*half,center+right*half+up*(-half),
                    center+right*(-half)+up*(-half),center+right*(-half)+up*half)
            }
            add(Facet(corners(.485f,.485f),normal.point(),Color(0xFF172C30),false,active))
            if (position.dot(normal) == 1) {
                val index = Geometry.stickers.indexOf(Sticker(position,normal))
                val color = when {
                    !centersOnly -> palette[Face.valueOf(cube.facelets[index].toString()).ordinal]
                    index%9 == 4 -> palette[side.ordinal]
                    else -> Color(0xFF98ACAE)
                }
                add(Facet(corners(.497f,.425f),normal.point(),color,true,active))
            }
        }
    }
}
