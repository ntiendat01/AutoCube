package vn.autocube

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.Assert.*
import org.junit.Test
import vn.autocube.cube.*
import vn.autocube.solver.SolveResult

class OverviewCompletionTest {
    private val cube = Cube("UUFUUFUUF"+"RRRRRRRRR"+"FFDFFDFFD"+"DDBDDBDDB"+"LLLLLLLLL"+"UBBUBBUBB")
    private fun snapshot() = Checkpoint(cube.facelets, SolveSession(cube, Move.parse("R' U U'"), 0, 7))

    private class Store(var snapshot: Checkpoint?) : SessionRepository {
        var fail = false
        var writes = 0
        override fun load() = snapshot
        override fun save(checkpoint: Checkpoint) {
            if (fail) error("Disk full")
            writes++
            snapshot = checkpoint
        }
    }
    private fun model(store: Store, scope: CoroutineScope) =
        AppViewModel(store, { SolveResult.Failed }, scope)
    private suspend fun AppViewModel.ready() = withTimeout(5000) { state.first { !it.busy } }

    @Test fun completesDirectlyFromAlignAndSurvivesReload() = runBlocking {
        val store = Store(snapshot())
        val vm = model(store, this)
        vm.ready()
        vm.resume()
        assertTrue(vm.state.value.resumeCheck)
        vm.completeFromOverview(7, 0)
        vm.ready()
        assertEquals(Screen.Complete, vm.state.value.screen)
        assertNull(store.snapshot!!.session)
        assertEquals(emptyDraft(), store.snapshot!!.draft)
        val restored = model(store, this)
        restored.ready()
        assertNull(restored.state.value.session)
        assertNull(restored.state.value.previous)
    }

    @Test fun guideCompletionDoesNotRequireConfirmingEveryMoveAndRejectsDuplicates() = runBlocking {
        val store = Store(snapshot())
        val vm = model(store, this)
        vm.ready()
        vm.resume()
        vm.unchangedSincePause()
        vm.aligned()
        vm.completeFromOverview(7, 0)
        vm.completeFromOverview(7, 0)
        vm.ready()
        assertEquals(Screen.Complete, vm.state.value.screen)
        assertEquals(1, store.writes)
        assertNull(store.snapshot!!.session)
    }

    @Test fun rejectsWrongScreenStaleEventsAndRecovery() = runBlocking {
        val store = Store(snapshot())
        val vm = model(store, this)
        vm.ready()
        vm.completeFromOverview(7, 0)
        vm.resume()
        vm.completeFromOverview(6, 0)
        vm.completeFromOverview(7, 1)
        vm.recover()
        vm.completeFromOverview(7, 0)
        assertEquals(0, store.writes)
        assertEquals(snapshot(), store.snapshot)
        vm.dismissRecovery()
        vm.unchangedSincePause()
        vm.aligned()
        vm.confirm(7, 0)
        vm.ready()
        vm.completeFromOverview(7, 0)
        assertEquals(1, store.snapshot!!.session!!.confirmed)
    }

    @Test fun failedSaveKeepsPlanAndAllowsRetry() = runBlocking {
        val store = Store(snapshot())
        val vm = model(store, this)
        vm.ready()
        vm.resume()
        store.fail = true
        vm.completeFromOverview(7, 0)
        vm.ready()
        assertEquals(snapshot(), store.snapshot)
        assertNotNull(vm.state.value.session)
        assertNotNull(vm.state.value.error)
        store.fail = false
        vm.completeFromOverview(7, 0)
        vm.ready()
        assertEquals(Screen.Complete, vm.state.value.screen)
        assertNull(store.snapshot!!.session)
    }
}
