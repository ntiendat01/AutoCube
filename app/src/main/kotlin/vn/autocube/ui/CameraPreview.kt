package vn.autocube.ui

import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.CameraState
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import vn.autocube.R
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.Observer
import androidx.lifecycle.LiveData
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicReference
import vn.autocube.vision.*

@Composable
fun CameraPreview(target: ScanTarget, observation: FaceObservation?, onObservation: (FaceObservation?) -> Unit, onError: () -> Unit) {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val latestResult by rememberUpdatedState(onObservation)
    val latestError by rememberUpdatedState(onError)
    val preview = remember { PreviewView(context).apply { implementationMode = PreviewView.ImplementationMode.COMPATIBLE } }
    val viewportSize = remember { AtomicReference(0 to 0) }
    val main = remember { ContextCompat.getMainExecutor(context) }
    DisposableEffect(owner, preview, target) {
        var active = true
        var cameraStates: LiveData<CameraState>? = null
        val stateObserver = Observer<CameraState> { state -> if (active && state.error != null) latestError() }
        val worker = Executors.newSingleThreadExecutor()
        val controller = LifecycleCameraController(context)
        val listener = android.view.View.OnLayoutChangeListener { _, l,t,r,b,_,_,_,_ -> viewportSize.set((r-l) to (b-t)) }
        preview.addOnLayoutChangeListener(listener)
        val analyzer = FaceAnalyzer(target, {viewportSize.get()}) { result ->
            main.execute {
                if (active && owner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) latestResult(result)
            }
        }
        try {
            controller.cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
            controller.setEnabledUseCases(CameraController.IMAGE_ANALYSIS)
            controller.imageAnalysisBackpressureStrategy = ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST
            controller.setImageAnalysisAnalyzer(worker, analyzer)
            preview.controller = controller
            controller.bindToLifecycle(owner)
            controller.initializationFuture.addListener({
                if (active) {
                    try {
                        controller.initializationFuture.get()
                        cameraStates = controller.cameraInfo?.cameraState
                        cameraStates?.observe(owner,stateObserver)
                    } catch (_: Exception) { latestError() }
                }
            }, main)
        } catch (_: Exception) { latestError() }
        onDispose {
            active = false
            cameraStates?.removeObserver(stateObserver)
            preview.removeOnLayoutChangeListener(listener)
            controller.clearImageAnalysisAnalyzer()
            controller.unbind()
            preview.controller = null
            worker.shutdown()
        }
    }
    Box(Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(28.dp))) {
        AndroidView(factory = { preview }, modifier = Modifier.fillMaxSize())
        Reticle(observation)
    }
}

@Composable
private fun Reticle(observation: FaceObservation?) {
    val warning = Color(0xFFFFD166)
    val guesses = observation?.guesses
    val uncertain = guesses?.mapIndexed { index, guess ->
        guess.uncertain || (index == 4 && observation.hint in listOf(ScanHint.WrongCenter, ScanHint.Duplicate))
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(Modifier.fillMaxSize(FrameSampler.SPAN)) {
            repeat(3) { row ->
                Row(Modifier.weight(1f)) {
                    repeat(3) { column ->
                        val index = row * 3 + column
                        val check = uncertain?.get(index) == true
                        val outline = if (check) warning else Mint
                        val shape = RoundedCornerShape(9.dp)
                        Box(Modifier.weight(1f).fillMaxHeight().padding(1.dp)
                            .border(1.dp, Ink, shape).padding(1.dp)
                            .border(1.5.dp, outline, shape).padding(1.5.dp)
                            .border(1.dp, Ink, shape).padding(5.dp)) {
                            guesses?.get(index)?.let { guess ->
                                Row(verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.background(if (check) warning else Ink, CircleShape).padding(3.dp)) {
                                    Box(Modifier.size(13.dp).background(StickerColors[guess.face.ordinal], CircleShape))
                                    if (check) Text(stringResource(R.string.question_mark), color = Ink,
                                        fontSize = 12.sp, lineHeight = 13.sp, modifier = Modifier.padding(horizontal = 2.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
