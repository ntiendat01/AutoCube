package vn.autocube

import android.app.Application
import androidx.core.content.edit
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ExperienceOptions(
    val haptics: Boolean = true, val reducedMotion: Boolean = false, val slow: Boolean = false
)

/** Small app-private preferences, independent of the Rubik checkpoint. */
class ExperienceViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("experience", 0)
    private val mutable = MutableStateFlow(ExperienceOptions(
        prefs.getBoolean("haptics", true), prefs.getBoolean("reduced_motion", false),
        prefs.getBoolean("slow", false)))
    val options = mutable.asStateFlow()

    fun update(next: ExperienceOptions) {
        if (next == mutable.value) return
        prefs.edit {
            putBoolean("haptics", next.haptics)
            putBoolean("reduced_motion", next.reducedMotion)
            putBoolean("slow", next.slow)
        }
        mutable.value = next
    }
}
