package vn.autocube.data

import android.content.Context
import android.util.AtomicFile
import org.json.JSONObject
import org.json.JSONArray
import vn.autocube.cube.*

/** Atomic checkpoints; callers serialize all access on IO. No camera images. */
class SessionStore(context: Context) {
    private val file = AtomicFile(context.filesDir.resolve("session.json"))
    data class Snapshot(val draft: String, val session: SolveSession?, val samples: List<Int?>, val scheme: ColorScheme)
    fun load(): Snapshot? {
        if (!file.baseFile.exists()) return null
        val json = JSONObject(file.openRead().bufferedReader().use { it.readText() })
        val scheme = when (json.getInt("schemaVersion")) {
            1 -> ColorScheme()
            2 -> ColorScheme.decode(json.getString("scheme"))
            else -> error("Unsupported session")
        }
        val draft = json.getString("draft")
        require(draft.length == 54 && draft.all { it in "URFDLB?" })
        val session = if (json.has("initial")) {
            val cube = Cube(json.getString("initial"))
            require(CubeValidator.validate(cube).valid != null)
            SolveSession(cube, Move.parse(json.getString("moves")), json.getInt("confirmed"), json.getLong("revision"))
        } else null
        val raw = json.optJSONArray("samples")
        val samples = List(54) { i -> if (raw == null || raw.isNull(i)) null else raw.getInt(i).also { require(it in 0..0xFFFFFF) } }
        return Snapshot(draft, session, samples, scheme)
    }
    fun save(draft: String, session: SolveSession?, samples: List<Int?>, scheme: ColorScheme) {
        val json = JSONObject().put("schemaVersion", 2).put("scheme", scheme.encode()).put("draft", draft)
            .put("samples", JSONArray(samples.map { it ?: JSONObject.NULL }))
        session?.let {
            json.put("initial", it.initial.facelets).put("moves", it.moves.joinToString(" "))
                .put("confirmed", it.confirmed).put("revision", it.revision)
        }
        val stream = file.startWrite()
        try { stream.write(json.toString().toByteArray()); file.finishWrite(stream) }
        catch (e: Exception) { file.failWrite(stream); throw e }
    }
    fun clear() = file.delete()
}
