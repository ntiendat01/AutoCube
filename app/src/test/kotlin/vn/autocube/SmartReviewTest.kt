package vn.autocube

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.Assert.*
import org.junit.Test
import vn.autocube.cube.*
import vn.autocube.solver.SolveResult
import vn.autocube.vision.*

class SmartReviewTest {
    private class Store(var saved: Checkpoint) : SessionRepository {
        var fail=false
        override fun load()=saved
        override fun save(checkpoint: Checkpoint) { if(fail) error("Disk full");saved=checkpoint }
    }
    private suspend fun AppViewModel.ready()=withTimeout(5000) { state.first { !it.busy } }
    private val solved=Cube.SOLVED.facelets
    private fun frame(face: Face)=FaceObservation(List(9){Rgb(20,30,200)},List(9){ColorGuess(face,false)},ScanHint.Ready,0,false)

    @Test fun diagnosticsDistinguishMissingCountsAndGlobalValidity() {
        assertEquals(listOf(45,46),ReviewAnalysis.inspect(solved.replaceRange(45,47,"??")).missing)
        val count=ReviewAnalysis.inspect(solved.replaceRange(0,1,"R"))
        assertEquals(10,count.counts[1]);assertEquals(8,count.counts[0])
        assertEquals(CubeIssue.ColorCount,count.issue);assertFalse(count.valid)
        val flipped=solved.toCharArray().also { it[5]='R';it[10]='U' }
        assertEquals(CubeIssue.EdgeFlip,ReviewAnalysis.inspect(String(flipped)).issue)
        assertTrue(ReviewAnalysis.inspect(solved).valid)
    }
    @Test fun invalidDraftNeverCallsSolver()= runBlocking {
        var calls=0
        val store=Store(Checkpoint(solved.replaceRange(0,1,"R")))
        val vm=AppViewModel(store,{ calls++;SolveResult.Failed },this)
        vm.ready();vm.openReview();vm.solve();yield()
        assertEquals(0,calls);assertFalse(vm.state.value.solving)
    }
    @Test fun targetedRescanCancelAndReloadKeepOriginalDraftAndScheme()= runBlocking {
        val original=Checkpoint(solved,scheme=ColorScheme(CubeColor.Yellow,CubeColor.Green))
        // Review rescan is only allowed on a draft, never an active solution.
        val store=Store(original.copy(session=null))
        val vm=AppViewModel(store,{SolveResult.Failed},this)
        vm.ready();vm.openReview();vm.rescan(Face.B)
        assertEquals(Face.B,vm.state.value.scanFace)
        vm.chooseScanFace(Face.F);assertEquals(Face.B,vm.state.value.scanFace)
        vm.back();assertEquals(Screen.Review,vm.state.value.screen)
        assertNull(vm.state.value.rescanFace);assertEquals(original.copy(session=null),store.saved)
        vm.rescan(Face.D);vm.openReview();assertEquals(Screen.Review,vm.state.value.screen)
        val reload=AppViewModel(store,{SolveResult.Failed},this);reload.ready()
        assertEquals(original.scheme,reload.state.value.scheme);assertEquals(solved,reload.state.value.draft)
    }
    @Test fun saveReplacesOnlyChosenFaceAndPreservesManualEditsWithRetry()= runBlocking {
        val raw=List<Int?>(54){if(it==0)null else it+100}
        val original=Checkpoint(solved.replaceRange(0,1,"L"),samples=raw)
        val store=Store(original)
        val vm=AppViewModel(store,{SolveResult.Failed},this)
        vm.ready();vm.openReview();vm.rescan(Face.B)
        val labels="BRBRBRBRB"
        vm.saveScan(Face.F,frame(Face.F),"FFFFFFFFF",emptySet())
        assertEquals(original,store.saved)
        store.fail=true
        vm.saveScan(Face.B,frame(Face.B),labels,setOf(0));vm.ready()
        assertEquals(original,store.saved);assertEquals(Face.B,vm.state.value.rescanFace)
        store.fail=false
        vm.saveScan(Face.B,frame(Face.B),labels,setOf(0));vm.ready()
        assertEquals(original.draft.take(45),store.saved.draft.take(45))
        assertEquals(raw.take(45),store.saved.samples.take(45))
        assertEquals(labels,store.saved.draft.takeLast(9));assertNull(store.saved.samples[45])
        assertEquals(Screen.Review,vm.state.value.screen);assertNull(vm.state.value.rescanFace)
        vm.saveScan(Face.B,frame(Face.B),"BBBBBBBBB",emptySet());assertEquals(labels,store.saved.draft.takeLast(9))
    }
}
