package ie.tus.mindspace.ui.screens

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import ie.tus.mindspace.MindSpaceApplication
import ie.tus.mindspace.data.Meditation
import ie.tus.mindspace.data.MeditationType
import ie.tus.mindspace.data.MoodLog
import ie.tus.mindspace.data.meditations
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

// Holds the Meditate tab's data: today's mood (for the suggestion) and the chosen filter chip.
class MeditateViewModel(application: Application) : AndroidViewModel(application) {
    private val moodDao = (application as MindSpaceApplication).database.moodDao()

    // Today's latest mood, or null if none was logged today.
    val todayMood: StateFlow<MoodLog?> = moodDao.latestMoodSince(startOfToday())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // The selected filter chip: Guided, Timed, or null for "All".
    var selectedType by mutableStateOf<MeditationType?>(null)

    // The meditations to show in the list, depending on the selected chip.
    fun visibleMeditations(): List<Meditation> {
        val type = selectedType ?: return meditations
        return meditations.filter { it.type == type }
    }

    // Picks one meditation to suggest, based on today's mood name (null = no mood logged).
    fun suggestionFor(mood: String?): Meditation {
        val id = when (mood) {
            "Anxious" -> "calming-breath"
            "Low" -> "body-scan"
            "Great", "Good" -> "gratitude"
            else -> "quiet-5" // "Okay" or no mood yet
        }
        return meditations.first { it.id == id }
    }
}
