package vn.autocube.cube

/** No images. One recovery draft may retain one verified plan until replacement succeeds. */
data class SavedPlan(
    val draft: String,
    val session: SolveSession,
    val samples: List<Int?>,
    val scheme: ColorScheme
)

data class Checkpoint(
    val draft: String,
    val session: SolveSession? = null,
    val samples: List<Int?> = List(54) { null },
    val scheme: ColorScheme = ColorScheme(),
    val previous: SavedPlan? = null
) {
    init {
        require(draft.length == 54 && draft.all { it in "URFDLB?" })
        require(samples.size == 54)
        require(previous == null || session == null)
    }
}

interface SessionRepository {
    fun load(): Checkpoint?
    fun save(checkpoint: Checkpoint)
}
