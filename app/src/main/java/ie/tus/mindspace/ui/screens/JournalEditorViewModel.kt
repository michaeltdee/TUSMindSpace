package ie.tus.mindspace.ui.screens

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import ie.tus.mindspace.MindSpaceApplication
import ie.tus.mindspace.data.JournalEntry
import ie.tus.mindspace.data.MoodLog
import ie.tus.mindspace.sync.CloudSync
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Holds the journal editor's text and its Save/Delete actions.
// savedStateHandle contains the route's arguments, so we can read the {id} from "journal/edit/{id}".
class JournalEditorViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {
    private val database = (application as MindSpaceApplication).database
    private val journalDao = database.journalDao()

    // The id from the route, or null when writing a new entry.
    private val entryId: String? = savedStateHandle.get<String>("id")

    // The entry as it is in the database (null for a new entry until it is saved).
    var existingEntry by mutableStateOf<JournalEntry?>(null)
        private set

    // What is currently typed in the two text fields.
    var title by mutableStateOf("")
    var body by mutableStateOf("")

    // Today's latest mood, shown in a small card at the top of the editor.
    val todayMood: StateFlow<MoodLog?> = database.moodDao().latestMoodSince(startOfToday())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // When editing an existing entry, load it once and fill the text fields.
    init {
        if (entryId != null) {
            viewModelScope.launch {
                val entry = journalDao.getById(entryId)
                if (entry != null) {
                    existingEntry = entry
                    title = entry.title
                    body = entry.body
                }
            }
        }
    }

    // Saves the entry (new or edited) to Room, copies it to the cloud, then calls onDone
    // (which goes back to the list). We wait for the save to finish before leaving.
    fun save(onDone: () -> Unit) {
        viewModelScope.launch {
            val entry = existingEntry
            val entryToSave = if (entry == null) {
                JournalEntry(title = title, body = body)
            } else {
                entry.copy(title = title, body = body, updatedAt = System.currentTimeMillis())
            }
            journalDao.save(entryToSave)
            CloudSync.uploadJournalEntry(entryToSave)
            onDone()
        }
    }

    // Deletes the entry being edited (from Room and from the cloud), then calls onDone.
    fun delete(onDone: () -> Unit) {
        val entry = existingEntry ?: return
        viewModelScope.launch {
            journalDao.delete(entry)
            CloudSync.deleteJournalEntry(entry.id)
            onDone()
        }
    }
}
