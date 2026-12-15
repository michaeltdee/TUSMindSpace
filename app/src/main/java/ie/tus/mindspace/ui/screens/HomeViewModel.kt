package ie.tus.mindspace.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import ie.tus.mindspace.MindSpaceApplication
import ie.tus.mindspace.data.MeditationSession
import ie.tus.mindspace.data.Mood
import ie.tus.mindspace.data.MoodLog
import ie.tus.mindspace.sync.CloudSync
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

// Holds the Home screen's data and actions. It survives screen rotation, unlike the composable.
// AndroidViewModel gives us the Application, which is where the shared database lives.
// The Session complete screen re-uses it too, because it needs the same sessions list.
class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val database = (application as MindSpaceApplication).database
    private val moodDao = database.moodDao()

    // Today's latest mood (null if none yet). stateIn turns Room's Flow into a StateFlow
    // the screen can read, and keeps it up to date while the screen is showing.
    val todayMood: StateFlow<MoodLog?> = moodDao.latestMoodSince(startOfToday())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Every saved meditation session, for the streak and the minutes this week.
    val sessions: StateFlow<List<MeditationSession>> = database.meditationSessionDao().allSessions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Saves the tapped mood in the background. The Flow above then sends the new value to the screen.
    // After saving to Room, it is also copied to the cloud (if Firebase is set up).
    fun saveMood(mood: Mood) {
        viewModelScope.launch {
            val moodLog = MoodLog(mood = mood.name)
            moodDao.insert(moodLog)
            CloudSync.uploadMood(moodLog)
        }
    }
}

// Midnight today, in epoch millis, so we only look at moods logged today.
// Outside the class so the journal editor can use it too.
fun startOfToday(): Long {
    return LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
}
