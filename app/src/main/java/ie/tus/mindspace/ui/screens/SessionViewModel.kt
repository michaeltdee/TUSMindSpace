package ie.tus.mindspace.ui.screens

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import ie.tus.mindspace.data.meditations
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Runs the countdown timer for one meditation session.
// The meditation's id comes from the route "session/{meditationId}" through savedStateHandle.
class SessionViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {
    // The meditation that was tapped (ids always come from our own list, so it is always found).
    val meditation = meditations.first { it.id == savedStateHandle.get<String>("meditationId") }

    // The full length of the session, and how many seconds are left.
    val totalSeconds = meditation.minutes * 60
    var secondsLeft by mutableIntStateOf(totalSeconds)
        private set

    // True while the Pause button has been pressed.
    var isPaused by mutableStateOf(false)
        private set

    // The timer: a coroutine that waits one second, then takes one second off (unless paused),
    // until no time is left. delay() pauses this coroutine without freezing the screen.
    private val timerJob = viewModelScope.launch {
        while (secondsLeft > 0) {
            delay(1000)
            if (!isPaused) {
                secondsLeft -= 1
            }
        }
    }

    // Pause button pauses, Resume button carries on.
    fun togglePause() {
        isPaused = !isPaused
    }

    // End button: stops the timer coroutine.
    fun end() {
        timerJob.cancel()
    }
}
