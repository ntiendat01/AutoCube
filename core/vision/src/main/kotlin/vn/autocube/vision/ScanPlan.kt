package vn.autocube.vision

import vn.autocube.cube.Face

object ScanPlan {
    val order = listOf(Face.F, Face.R, Face.B, Face.L, Face.U, Face.D)
    fun top(face: Face) = when (face) { Face.U -> Face.B; Face.D -> Face.F; else -> Face.U }
    /** Reclassify only camera-sourced cells. Manual corrections have a null raw sample. */
    fun merge(draft: String, raw: List<Int?>): String {
        require(draft.length == 54 && raw.size == 54)
        val centers = Face.entries.mapNotNull { f -> raw[f.ordinal*9+4]?.let { f to Rgb.unpack(it) } }.toMap()
        if (centers.size != 6) return draft
        return draft.mapIndexed { index, previous ->
            if (index%9 == 4) Face.entries[index/9].name[0]
            else raw[index]?.let {
                val guess = ColorReader.classify(Rgb.unpack(it),centers)
                if (guess.uncertain) '?' else guess.face.name[0]
            } ?: previous
        }.joinToString("")
    }
}
