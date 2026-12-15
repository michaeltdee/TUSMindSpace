package ie.tus.mindspace.ui.screens

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import ie.tus.mindspace.MindSpaceApplication
import ie.tus.mindspace.data.MeditationSession
import ie.tus.mindspace.data.meditations
import ie.tus.mindspace.sync.CloudSync
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Runs the countdown timer for one meditation session, and saves the session when it ends.
// The meditation's id comes from the route "session/{meditationId}" through savedStateHandle.
class SessionViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {
    private val sessionDao = (application as MindSpaceApplication).database.meditationSessionDao()

    // The meditation that was tapped (ids always come from our own list, so it is always found).
    val meditation = meditations.first { it.id == savedStateHandle.get<String>("meditationId") }

    // The full length of the session, and how many seconds are left.
    val totalSeconds = meditation.minutes * 60
    var secondsLeft by mutableIntStateOf(totalSeconds)
        private set

    // True while the Pause button has been pressed.
    var isPaused by mutableStateOf(false)
        private set

    // Null while the session is running. When it ends, set to the number of seconds done,
    // which tells the screen to move on.
    var finishedSeconds by mutableStateOf<Int?>(null)
        private set

    // The timer: a coroutine that waits one second, then takes one second off (unless paused),
    // until no time is left. delay() pauses this coroutine without freezing the screen.
    // When the time runs out, the session is saved automatically.
    private val timerJob = viewModelScope.launch {
        while (secondsLeft > 0) {
            delay(1000)
            if (!isPaused) {
                secondsLeft -= 1
            }
        }
        finish()
    }

    // Pause button pauses, Resume button carries on.
    fun togglePause() {
        isPaused = !isPaused
    }

    // End button: stops the timer coroutine, then finishes the session early.
    fun end() {
        timerJob.cancel()
        viewModelScope.launch { finish() }
    }

    // Saves the session if at least 60 seconds were done (very short sessions don't count),
    // then sets finishedSeconds so the screen moves on.
    private suspend fun finish() {
        val secondsDone = totalSeconds - secondsLeft
        if (secondsDone >= 60) {
            val session = MeditationSession(meditationId = meditation.id, title = meditation.title, seconds = secondsDone)
            sessionDao.insert(session)
            CloudSync.uploadSession(session) // copy to the cloud too (if Firebase is set up)
        }
        finishedSeconds = secondsDone
    }
}
