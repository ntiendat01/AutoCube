package vn.autocube

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import vn.autocube.cube.*
import vn.autocube.data.SessionStore
import vn.autocube.solver.*
import vn.autocube.vision.*

enum class Screen { Home, Setup, Scan, Review, Align, Guide, Check, Complete, History }
enum class RecoveryPage { Choices, Mistake, Compare }
data class AppState(
    val screen: Screen = Screen.Home, val draft: String = emptyDraft(), val session: SolveSession? = null,
    val scheme: ColorScheme = ColorScheme(),
    val samples: List<Int?> = List(54) { null }, val scanFace: Face = Face.F,
    val busy: Boolean = true, val solving: Boolean = false, val error: Int? = null, val recovery: Boolean = false,
    val recoveryPage: RecoveryPage = RecoveryPage.Choices, val resumeCheck: Boolean = false,
    val rescanFace: Face? = null, val feedbackTick: Long = 0,
    val previous: SavedPlan? = null, val solveStage: SolveStage = SolveStage.Idle
)
fun emptyDraft() = (0..53).joinToString("") { if (it % 9 == 4) Face.entries[it / 9].name else "?" }

class AppViewModel(
    private val store: SessionRepository,
    private val solveCube: suspend (ValidCube) -> SolveResult,
    private val scopeOverride: CoroutineScope? = null,
    private val solverStages: StateFlow<SolveStage>? = null
) : ViewModel() {
    constructor(app: Application) : this(app, TwoPhaseSolver { app.assets.open("solver-tables-v1.acb") })
    private constructor(app: Application, engine: TwoPhaseSolver) : this(SessionStore(app), { engine.solve(it) }, null, engine.stage)
    private val scope get() = scopeOverride ?: viewModelScope
    private val mutable = MutableStateFlow(AppState())
    val state = mutable.asStateFlow()
    private var solveJob: Job? = null
    private var needsAlignment = false
    init {
        if (solverStages != null) scope.launch {
            solverStages.collect { stage -> mutable.update { it.copy(solveStage = stage) } }
        }
        scope.launch {
            try {
                val saved = withContext(Dispatchers.IO) { store.load() }
                mutable.value = AppState(draft = saved?.draft ?: emptyDraft(), session = saved?.session, samples = saved?.samples ?: List(54){null}, scheme = saved?.scheme ?: ColorScheme(), previous = saved?.previous, resumeCheck = saved?.session != null, busy = false)
            } catch (_: Exception) { mutable.value = AppState(busy = false, error = R.string.restore_failed) }
        }
    }
    fun openScan() { if (mutable.value.session != null) { startRecovery(); return }; if (!mutable.value.busy) mutable.value = mutable.value.copy(screen = Screen.Setup, error = null) }
    fun setGrip(scheme: ColorScheme) {
        val s = mutable.value
        if (!s.busy && s.screen == Screen.Setup && s.draft == emptyDraft() && s.samples.all { it == null }) {
            mutable.value = s.copy(scheme = scheme)
        }
    }
    fun beginScan() {
        val s = mutable.value
        val face = ScanPlan.order.firstOrNull { s.samples[it.ordinal*9+4] == null } ?: Face.F
        mutable.value = s.copy(screen = Screen.Scan, scanFace = face)
    }
    fun rescan(face: Face) {
        val s = mutable.value
        if (s.busy || s.screen != Screen.Review || s.session != null) return
        mutable.value = s.copy(screen = Screen.Scan, scanFace = face, rescanFace = face, error = null)
    }
    fun chooseScanFace(face: Face) {
        if (!mutable.value.busy && mutable.value.rescanFace == null) mutable.value = mutable.value.copy(scanFace = face)
    }
    fun saveScan(face: Face, frame: FaceObservation, labels: String, edited: Set<Int>) {
        val s = mutable.value
        if (s.busy || s.screen != Screen.Scan || s.scanFace != face || !frame.canCapture || labels.length != 9) return
        if (labels[4] != face.name[0] || frame.guesses[4].face != face || labels.any { it !in "URFDLB" }) return
        val raw = s.samples.toMutableList()
        val draft = s.draft.toCharArray()
        for (i in 0..8) {
            val index = face.ordinal*9+i
            draft[index] = labels[i]
            raw[index] = if (i in edited && i != 4) null else frame.colors[i].packed
        }
        val complete = Face.entries.all { raw[it.ordinal*9+4] != null }
        val merged = if (complete && s.rescanFace == null) ScanPlan.merge(String(draft),raw) else String(draft)
        val next = ScanPlan.order.firstOrNull { raw[it.ordinal*9+4] == null } ?: face
        checkpoint(s.copy(draft = merged, samples = raw.toList(), session = null, scanFace = next,
            screen = if (complete || s.rescanFace != null) Screen.Review else Screen.Scan, rescanFace = null, error = null), feedback = true)
    }
    fun openReview() { if (!mutable.value.busy) mutable.value = mutable.value.copy(screen = Screen.Review, rescanFace = null, error = null) }
    fun resume() {
        val s = mutable.value
        if (s.busy) return
        mutable.value = s.copy(screen = if (s.session == null && s.samples.any{it != null} && s.samples.filterIndexed{i,_->i%9==4}.any{it==null}) Screen.Setup else if (s.session == null) Screen.Review else Screen.Align, resumeCheck = s.session != null, error = null)
    }
    fun back() {
        if (mutable.value.busy && !mutable.value.solving) return
        if (mutable.value.rescanFace != null) { openReview(); return }
        if (mutable.value.screen == Screen.History) { leaveHistory(); return }
        solveJob?.cancel()
        mutable.value = mutable.value.copy(screen = Screen.Home, busy = false, solving = false, recovery = false)
    }
    fun dismissError() { mutable.value = mutable.value.copy(error = null) }
    fun edit(index: Int, face: Face) {
        if (mutable.value.busy || index % 9 == 4) return
        val chars = mutable.value.draft.toCharArray(); chars[index] = face.name[0]
        val raw = mutable.value.samples.toMutableList(); raw[index] = null
        checkpoint(mutable.value.copy(draft = String(chars), samples = raw.toList(), session = null, error = null))
    }
    fun rotate(face: Face) {
        val s = mutable.value
        if (s.busy) return
        val a = s.draft.toCharArray(); val start = face.ordinal * 9
        val order = intArrayOf(6,3,0,7,4,1,8,5,2)
        for (i in 0..8) a[start+i] = s.draft[start+order[i]]
        val raw = s.samples.toMutableList()
        for (i in 0..8) raw[start+i] = s.samples[start+order[i]]
        checkpoint(s.copy(draft = String(a), samples = raw.toList(), session = null))
    }
    fun newCube(scan: Boolean = true) { if (!mutable.value.busy) checkpoint(AppState(screen = if (scan) Screen.Setup else Screen.Review, busy = false)) }
    fun solve() {
        val s = mutable.value
        if (s.busy || '?' in s.draft) return
        val validation = CubeValidator.validate(Cube(s.draft))
        val valid = validation.valid ?: run { mutable.value = s.copy(error = R.string.invalid_cube); return }
        mutable.value = s.copy(busy = true, solving = true, error = null)
        solveJob = scope.launch {
            try {
                val result = solveCube(valid)
                ensureActive()
                when (result) {
                    is SolveResult.Success -> {
                        val session = SolveSession(valid.cube, result.moves, revision = (s.previous?.session?.revision ?: -1) + 1)
                        mutable.value = mutable.value.copy(solving = false)
                        saveAndPublish(s.copy(session = session, previous = null, resumeCheck = false, screen = if (session.finished) Screen.Check else Screen.Align))
                    }
                    SolveResult.Timeout -> mutable.value = s.copy(error = R.string.timeout)
                    SolveResult.Failed -> mutable.value = s.copy(error = R.string.solve_failed)
                }
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { mutable.value = s.copy(error = R.string.solve_failed) }
        }
    }
    fun cancelSolve() {
        if (!mutable.value.solving) return
        solveJob?.cancel(); mutable.value = mutable.value.copy(busy = false, solving = false)
    }
    fun pauseGuide() {
        needsAlignment = true
        if (mutable.value.screen in listOf(Screen.Guide, Screen.History, Screen.Check)) mutable.value = mutable.value.copy(screen = Screen.Align, resumeCheck = true)
    }
    fun aligned() {
        if (mutable.value.busy || mutable.value.resumeCheck || mutable.value.screen != Screen.Align) return
        needsAlignment = false
        val session = mutable.value.session ?: return
        mutable.value = mutable.value.copy(screen = if (session.finished) Screen.Check else Screen.Guide, recovery = false)
    }
    fun confirm(revision: Long, index: Int) {
        val s = mutable.value
        if (s.busy || s.screen != Screen.Guide || s.recovery) return
        val old = s.session ?: return
        val next = old.confirm(revision, index)
        if (next == old) return
        checkpoint(s.copy(session = next, screen = if (next.finished) Screen.Check else Screen.Guide), feedback = true)
    }
    fun recover() {
        if (!mutable.value.busy && mutable.value.session != null)
            mutable.value = mutable.value.copy(recovery = true, recoveryPage = RecoveryPage.Choices)
    }
    fun recoveryPage(page: RecoveryPage) {
        if (!mutable.value.busy) mutable.value = mutable.value.copy(recoveryPage = page)
    }
    fun dismissRecovery() { if (!mutable.value.busy) mutable.value = mutable.value.copy(recovery = false) }
    fun realign() {
        if (!mutable.value.busy) mutable.value = mutable.value.copy(recovery = false, screen = Screen.Align)
    }
    fun unchangedSincePause() {
        if (!mutable.value.busy) mutable.value = mutable.value.copy(resumeCheck = false)
    }
    fun undo(revision: Long, index: Int) {
        val s = mutable.value
        val session = s.session ?: return
        if (s.busy || !s.recovery || s.recoveryPage != RecoveryPage.Mistake ||
            session.revision != revision || session.confirmed != index || index == 0) return
        checkpoint(s.copy(session = session.undoConfirmation(), recovery = false, resumeCheck = true, screen = Screen.Align))
    }
    fun startRecovery() {
        val s = mutable.value
        val session = s.session ?: return
        if (s.busy) return
        checkpoint(AppState(screen = Screen.Setup, scheme = s.scheme, busy = false,
            previous = SavedPlan(s.draft, session, s.samples.toList(), s.scheme)))
    }
    fun restorePrevious() {
        val s = mutable.value
        val old = s.previous ?: return
        if (s.busy) return
        checkpoint(AppState(screen = Screen.Align, draft = old.draft, session = old.session.copy(revision = old.session.revision + 1),
            samples = old.samples, scheme = old.scheme, resumeCheck = true, busy = false))
    }
    private var historyReturn = Screen.Align
    fun openHistory() {
        val s = mutable.value
        if (s.busy || s.screen !in listOf(Screen.Guide, Screen.Check) || s.session == null || s.session.confirmed == 0) return
        historyReturn = s.screen
        mutable.value = s.copy(screen = Screen.History, recovery = false)
    }
    fun leaveHistory() {
        if (mutable.value.screen == Screen.History) mutable.value = mutable.value.copy(screen = historyReturn)
    }
    /** Explicit physical completion from the full plan, independent of per-move progress. */
    fun completeFromOverview(revision: Long, index: Int) {
        val s = mutable.value
        val session = s.session ?: return
        if (s.busy || s.recovery || s.screen !in listOf(Screen.Align, Screen.Guide) ||
            session.revision != revision || session.confirmed != index) return
        checkpoint(s.copy(screen = Screen.Complete, session = null, draft = emptyDraft(),
            samples = List(54) { null }, previous = null, resumeCheck = false))
    }
    fun completed() {
        if (mutable.value.screen == Screen.Check && mutable.value.session?.finished == true)
            checkpoint(mutable.value.copy(screen = Screen.Complete, session = null, draft = emptyDraft(), samples = List(54){null}))
    }
    private fun checkpoint(next: AppState, feedback: Boolean = false) {
        if (mutable.value.busy) return
        mutable.value = mutable.value.copy(busy = true)
        scope.launch { saveAndPublish(next, feedback) }
    }
    private suspend fun saveAndPublish(next: AppState, feedback: Boolean = false) {
        try {
            withContext(Dispatchers.IO) { store.save(Checkpoint(next.draft, next.session, next.samples, next.scheme, next.previous)) }
            mutable.value = next.copy(busy = false, solving = false,
                feedbackTick = mutable.value.feedbackTick + if (feedback) 1 else 0,
                screen = if (needsAlignment && next.screen in listOf(Screen.Guide, Screen.Check)) Screen.Align else next.screen,
                resumeCheck = next.resumeCheck || (needsAlignment && next.screen in listOf(Screen.Guide, Screen.Check)))
        } catch (_: Exception) { mutable.value = mutable.value.copy(busy = false, solving = false, error = R.string.save_failed) }
    }
}
