package vn.autocube

import vn.autocube.cube.Face
import vn.autocube.vision.ScanPlan

data class DraftProgress(val entered: Int, val scanned: Int, val nextFace: Face?) {
    val missing get() = 48 - entered
    val hasDraft get() = entered > 0 || scanned > 0

    companion object {
        fun inspect(draft: String, samples: List<Int?>): DraftProgress {
            val scanned = Face.entries.count { samples[it.ordinal * 9 + 4] != null }
            return DraftProgress(draft.indices.count { it % 9 != 4 && draft[it] != '?' }, scanned,
                ScanPlan.order.firstOrNull { samples[it.ordinal * 9 + 4] == null })
        }
    }
}
