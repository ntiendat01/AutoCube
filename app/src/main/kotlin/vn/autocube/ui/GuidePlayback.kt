package vn.autocube.ui

import android.animation.ValueAnimator
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** One animation per viewed step, shared by Guide and its full-screen dialog. */
@Stable
internal class GuidePlayback(val step: GuideStep, private val scope: CoroutineScope, private val reducedMotion: Boolean) {
    private val position = Animatable(0f)
    val progress get() = position.value
    val after get() = progress == 1f
    var playing by mutableStateOf(false)
        private set

    fun show(after: Boolean) {
        if (!playing) scope.launch { position.snapTo(if (after) 1f else 0f) }
    }

    fun replay(slow: Boolean) {
        if (playing) return
        if (reducedMotion || !ValueAnimator.areAnimatorsEnabled()) {
            show(!after)
            return
        }
        playing = true
        scope.launch {
            try {
                position.snapTo(0f)
                position.animateTo(1f, tween(if (slow) 1500 else 900))
            } finally {
                playing = false
            }
        }
    }
}

@Composable
internal fun rememberPlayback(step: GuideStep, slow: Boolean): GuidePlayback {
    val reduced = reduceCubeMotion()
    return key(step, reduced) {
        val scope = rememberCoroutineScope()
        val play = remember { GuidePlayback(step, scope, reduced) }
        LaunchedEffect(Unit) {
            if (step.reference && !reduced && ValueAnimator.areAnimatorsEnabled()) play.replay(slow)
        }
        play
    }
}
