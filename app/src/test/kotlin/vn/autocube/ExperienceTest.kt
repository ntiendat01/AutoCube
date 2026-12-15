package vn.autocube

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.Assert.*
import org.junit.Test
import vn.autocube.cube.*
import vn.autocube.solver.SolveResult
import vn.autocube.vision.*

class ExperienceTest {
    private class Store(var saved: Checkpoint) : SessionRepository {
        var fail = false
        override fun load() = saved
        override fun save(checkpoint: Checkpoint) { if (fail) error("disk"); saved = checkpoint }
    }
    private suspend fun AppViewModel.ready() = withTimeout(5000) { state.first { !it.busy } }
    private val right = Cube("UUFUUFUUF"+"RRRRRRRRR"+"FFDFFDFFD"+"DDBDDBDDB"+"LLLLLLLLL"+"UBBUBBUBB")

    @Test fun emptyDraftDoesNotCountCentersAndMixedProgressIsTruthful() {
        val raw = MutableList<Int?>(54) { null }
        assertFalse(DraftProgress.inspect(emptyDraft(), raw).hasDraft)
        val draft = emptyDraft().toCharArray()
        repeat(9) { draft[18 + it] = 'F'; raw[18 + it] = 100 }
        val scan = DraftProgress.inspect(String(draft), raw)
        assertEquals(1, scan.scanned)
        assertEquals(8, scan.entered)
        assertEquals(40, scan.missing)
        assertEquals(Face.R, scan.nextFace)
        draft[0] = 'R'
        val mixed = DraftProgress.inspect(String(draft), raw)
        assertEquals(1, mixed.scanned)
        assertEquals(9, mixed.entered)
        assertEquals(39, mixed.missing)
        assertEquals(48, DraftProgress.inspect(Cube.SOLVED.facelets, raw).entered)
    }

    @Test fun resumeRoutesScanToSetupManualToReviewAndPlanToAlignment() = runBlocking {
        suspend fun resume(checkpoint: Checkpoint): AppState {
            val vm = AppViewModel(Store(checkpoint), { SolveResult.Failed }, this)
            vm.ready(); vm.resume()
            return vm.state.value
        }
        assertEquals(Screen.Review, resume(Checkpoint(emptyDraft().replaceRange(0, 1, "R"))).screen)
        val raw = List<Int?>(54) { if (it in 18..26) 100 else null }
        assertEquals(Screen.Setup, resume(Checkpoint(emptyDraft(), samples = raw)).screen)
        val plan = Checkpoint(right.facelets, SolveSession(right, Move.parse("R' U U'")))
        val state = resume(plan)
        assertEquals(Screen.Align, state.screen)
        assertTrue(state.resumeCheck)
        assertEquals(0, state.session!!.confirmed)
    }

    @Test fun feedbackOnlyFollowsSuccessfulUniqueCommitAndNeverReload() = runBlocking {
        val store = Store(Checkpoint(right.facelets, SolveSession(right, Move.parse("R' U U'"))))
        val vm = AppViewModel(store, { SolveResult.Failed }, this)
        vm.ready(); vm.resume(); vm.unchangedSincePause(); vm.aligned()
        assertEquals(0L, vm.state.value.feedbackTick)
        store.fail = true
        vm.confirm(0, 0); vm.ready()
        assertEquals(0L, vm.state.value.feedbackTick)
        store.fail = false
        vm.confirm(0, 0); vm.confirm(0, 0); vm.ready()
        assertEquals(1L, vm.state.value.feedbackTick)
        vm.confirm(0, 0)
        vm.recover(); vm.recoveryPage(RecoveryPage.Compare); vm.dismissRecovery()
        assertEquals(1L, vm.state.value.feedbackTick)
        assertEquals(1, store.saved.session!!.confirmed)
        val restored = AppViewModel(store, { SolveResult.Failed }, this)
        restored.ready()
        assertEquals(0L, restored.state.value.feedbackTick)
    }

    @Test fun scanFeedbackRequiresSavedFaceAndDuplicateIsIgnored() = runBlocking {
        val store = Store(Checkpoint(emptyDraft()))
        val vm = AppViewModel(store, { SolveResult.Failed }, this)
        vm.ready(); vm.openScan(); vm.beginScan()
        val frame = FaceObservation(List(9) { Rgb(10, 150, 40) },
            List(9) { ColorGuess(Face.F, false) }, ScanHint.Ready, 0, false)
        store.fail = true
        vm.saveScan(Face.F, frame, "FFFFFFFFF", emptySet()); vm.ready()
        assertEquals(0L, vm.state.value.feedbackTick)
        store.fail = false
        vm.saveScan(Face.F, frame, "FFFFFFFFF", emptySet()); vm.ready()
        vm.saveScan(Face.F, frame, "FFFFFFFFF", emptySet())
        assertEquals(1L, vm.state.value.feedbackTick)
        assertEquals(Face.R, vm.state.value.scanFace)
    }
}
