package vn.autocube.ui

import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.CameraState
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Offset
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
fun CameraPreview(onObservation: (FaceObservation?) -> Unit, onError: () -> Unit) {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val latestResult by rememberUpdatedState(onObservation)
    val latestError by rememberUpdatedState(onError)
    val preview = remember { PreviewView(context).apply { implementationMode = PreviewView.ImplementationMode.COMPATIBLE } }
    val viewportSize = remember { AtomicReference(0 to 0) }
    val main = remember { ContextCompat.getMainExecutor(context) }
    DisposableEffect(owner, preview) {
        var active = true
        var cameraStates: LiveData<CameraState>? = null
        val stateObserver = Observer<CameraState> { state -> if (active && state.error != null) latestError() }
        val worker = Executors.newSingleThreadExecutor()
        val controller = LifecycleCameraController(context)
        val listener = android.view.View.OnLayoutChangeListener { _, l,t,r,b,_,_,_,_ -> viewportSize.set((r-l) to (b-t)) }
        preview.addOnLayoutChangeListener(listener)
        val analyzer = FaceAnalyzer({viewportSize.get()}) { result ->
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
        Canvas(Modifier.fillMaxSize()) {
            val left = size.width*.12f; val top = size.height*.12f
            val width = size.width*.76f; val height = size.height*.76f
            for (i in 0..3) {
                val x = left + width*i/3; val y = top + height*i/3
                for ((color, thickness) in listOf(Ink to 4.dp.toPx(),Mint to 2.dp.toPx())) {
                    drawLine(color,Offset(x,top),Offset(x,top+height),thickness)
                    drawLine(color,Offset(left,y),Offset(left+width,y),thickness)
                }
            }
        }
    }
}
