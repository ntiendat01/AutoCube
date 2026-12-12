package vn.autocube.data

import android.content.Context
import android.util.AtomicFile
import org.json.JSONObject
import org.json.JSONArray
import vn.autocube.cube.*

/** Active draft and previous plan share one atomic transaction. Callers serialize IO. */
class SessionStore(context: Context) : SessionRepository {
    private val file = AtomicFile(context.filesDir.resolve("session.json"))

    override fun load(): Checkpoint? {
        if (!file.baseFile.exists()) return null
        return decode(JSONObject(file.openRead().bufferedReader().use { it.readText() }))
    }

    private fun decode(json: JSONObject): Checkpoint {
        val scheme = when (json.getInt("schemaVersion")) {
            1 -> ColorScheme()
            2, 3 -> ColorScheme.decode(json.getString("scheme"))
            else -> error("Unsupported session")
        }
        val session = if (json.has("initial")) {
            val cube = Cube(json.getString("initial"))
            require(CubeValidator.validate(cube).valid != null)
            SolveSession(cube, Move.parse(json.getString("moves")), json.getInt("confirmed"), json.getLong("revision"))
        } else null
        val raw = json.optJSONArray("samples")
        if (raw != null) require(raw.length() == 54)
        val samples = List(54) { i ->
            if (raw == null || raw.isNull(i)) null else raw.getInt(i).also { require(it in 0..0xFFFFFF) }
        }
        val previous = if (json.getInt("schemaVersion") == 3 && json.has("previous")) {
            val oldJson = json.getJSONObject("previous")
            require(!oldJson.has("previous"))
            val old = decode(oldJson)
            require(old.previous == null)
            SavedPlan(old.draft, requireNotNull(old.session), old.samples, old.scheme)
        } else null
        return Checkpoint(json.getString("draft"), session, samples, scheme, previous)
    }

    private fun encode(checkpoint: Checkpoint): JSONObject {
        val json = JSONObject().put("schemaVersion", 3).put("scheme", checkpoint.scheme.encode())
            .put("draft", checkpoint.draft).put("samples", JSONArray(checkpoint.samples.map { it ?: JSONObject.NULL }))
        checkpoint.session?.let {
            json.put("initial", it.initial.facelets).put("moves", it.moves.joinToString(" "))
                .put("confirmed", it.confirmed).put("revision", it.revision)
        }
        checkpoint.previous?.let {
            json.put("previous", encode(Checkpoint(it.draft, it.session, it.samples, it.scheme)))
        }
        return json
    }

    override fun save(checkpoint: Checkpoint) {
        val json = encode(checkpoint)
        val stream = file.startWrite()
        try { stream.write(json.toString().toByteArray()); file.finishWrite(stream) }
        catch (e: Exception) { file.failWrite(stream); throw e }
    }
}
