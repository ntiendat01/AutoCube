package vn.autocube

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.Assert.*
import org.junit.Test
import vn.autocube.cube.*
import vn.autocube.solver.SolveResult

class RecoveryTest {
    // Independent R fixture, with cancelling pairs to exercise multiple checkpoints.
    private val initial = Cube("UUFUUFUUF"+"RRRRRRRRR"+"FFDFFDFFD"+"DDBDDBDDB"+"LLLLLLLLL"+"UBBUBBUBB")
    private val moves = Move.parse("R' U U'")
    private fun original() = Checkpoint(initial.facelets, SolveSession(initial, moves, 1, 7),
        scheme = ColorScheme(CubeColor.Yellow, CubeColor.Green))

    private class MemoryStore(var snapshot: Checkpoint?) : SessionRepository {
        var fail = false
        override fun load() = snapshot
        override fun save(checkpoint: Checkpoint) {
            if (fail) error("Disk full")
            snapshot = checkpoint
        }
    }

    private suspend fun AppViewModel.awaitReady() = withTimeout(5000) { state.first { !it.busy } }
    private fun model(store: MemoryStore, scope: CoroutineScope,
        solver: suspend (ValidCube) -> SolveResult = { SolveResult.Success(moves) }) = AppViewModel(store, solver, scope)

    @Test fun recoveryDraftSurvivesReloadAndRestorationRequiresCheck() = runBlocking {
        val store = MemoryStore(original())
        val vm = model(store,this)
        vm.awaitReady()
        vm.resume()
        vm.aligned()
        assertEquals(Screen.Align,vm.state.value.screen)
        vm.unchangedSincePause()
        vm.aligned()
        vm.startRecovery()
        vm.awaitReady()
        assertEquals(original().session,store.snapshot!!.previous!!.session)
        vm.edit(0,Face.B)
        vm.awaitReady()
        assertEquals('B',store.snapshot!!.draft[0])
        val reloaded = model(store,this)
        reloaded.awaitReady()
        assertNotNull(reloaded.state.value.previous)
        reloaded.restorePrevious()
        reloaded.awaitReady()
        assertEquals(original().draft,store.snapshot!!.draft)
        assertEquals(1,store.snapshot!!.session!!.confirmed)
        assertEquals(8L,store.snapshot!!.session!!.revision)
        assertTrue(reloaded.state.value.resumeCheck)
        assertNull(store.snapshot!!.previous)
    }

    @Test fun undoRequiresExplicitAnswerAndRejectsRepeatedEvent() = runBlocking {
        val store = MemoryStore(original())
        val vm = model(store,this)
        vm.awaitReady()
        vm.undo(7,1)
        assertEquals(1,vm.state.value.session!!.confirmed)
        vm.recover()
        vm.recoveryPage(RecoveryPage.Mistake)
        vm.undo(7,1)
        vm.awaitReady()
        vm.undo(7,1)
        assertEquals(0,store.snapshot!!.session!!.confirmed)
        assertEquals(8L,store.snapshot!!.session!!.revision)
        vm.recover()
        vm.recoveryPage(RecoveryPage.Compare)
        vm.dismissRecovery()
        assertEquals(0,store.snapshot!!.session!!.confirmed)
    }

    @Test fun historyPauseAndDuplicateConfirmationDoNotSkipMoves() = runBlocking {
        val store = MemoryStore(original())
        val vm = model(store,this)
        vm.awaitReady()
        vm.resume(); vm.unchangedSincePause(); vm.aligned()
        vm.openHistory(); vm.openHistory()
        assertEquals(Screen.History,vm.state.value.screen)
        vm.confirm(7,1)
        assertEquals(original(),store.snapshot)
        vm.leaveHistory()
        assertEquals(Screen.Guide, vm.state.value.screen)
        vm.confirm(7,1); vm.confirm(7,1)
        vm.awaitReady()
        assertEquals(2,store.snapshot!!.session!!.confirmed)
        vm.openHistory(); vm.pauseGuide(); vm.leaveHistory()
        // Leaving history after a lifecycle pause must not bypass alignment.
        assertEquals(Screen.Align,vm.state.value.screen)
        assertTrue(vm.state.value.resumeCheck)
    }

    @Test fun failedWriteKeepsPreviousPlanAndRetryWorks() = runBlocking {
        val store = MemoryStore(original())
        val vm = model(store,this)
        vm.awaitReady()
        store.fail = true
        vm.startRecovery(); vm.awaitReady()
        assertEquals(original(),store.snapshot)
        assertNotNull(vm.state.value.error)
        store.fail = false
        vm.startRecovery(); vm.awaitReady()
        store.fail = true
        vm.restorePrevious(); vm.awaitReady()
        assertNotNull(vm.state.value.previous)
        assertNotNull(store.snapshot!!.previous)
        store.fail = false
        vm.restorePrevious(); vm.awaitReady()
        assertEquals(1,store.snapshot!!.session!!.confirmed)
    }

    @Test fun onlyVerifiedSuccessfulReplacementDiscardsBackup() = runBlocking {
        val store = MemoryStore(original())
        var response: SolveResult = SolveResult.Timeout
        val vm = model(store,this) { response }
        vm.awaitReady(); vm.startRecovery(); vm.awaitReady()
        for (i in initial.facelets.indices.filter { it % 9 != 4 }) {
            vm.edit(i,Face.valueOf(initial.facelets[i].toString())); vm.awaitReady()
        }
        vm.solve(); vm.awaitReady()
        assertNotNull(store.snapshot!!.previous)
        response = SolveResult.Success(listOf(Move(Face.U)))
        vm.solve(); vm.awaitReady()
        assertNotNull(store.snapshot!!.previous)
        response = SolveResult.Success(moves)
        vm.solve(); vm.awaitReady()
        assertNull(store.snapshot!!.previous)
        assertEquals(0,store.snapshot!!.session!!.confirmed)
        assertEquals(8L,store.snapshot!!.session!!.revision)
    }

    @Test fun cancelledSolverCannotReplaceRecoveryDraft() = runBlocking {
        val store = MemoryStore(original())
        val gate = CompletableDeferred<Unit>()
        val vm = model(store,this) { gate.await(); SolveResult.Success(moves) }
        vm.awaitReady(); vm.startRecovery(); vm.awaitReady()
        for (i in initial.facelets.indices.filter { it % 9 != 4 }) {
            vm.edit(i,Face.valueOf(initial.facelets[i].toString())); vm.awaitReady()
        }
        val before = store.snapshot
        vm.solve(); vm.cancelSolve(); gate.complete(Unit)
        yield()
        assertEquals(before,store.snapshot)
        assertFalse(vm.state.value.solving)
    }
}
