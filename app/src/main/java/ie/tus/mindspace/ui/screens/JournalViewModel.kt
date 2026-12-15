package ie.tus.mindspace.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import ie.tus.mindspace.MindSpaceApplication
import ie.tus.mindspace.data.JournalEntry
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

// Holds the Journal tab's data: every journal entry from the database, newest first.
class JournalViewModel(application: Application) : AndroidViewModel(application) {
    private val journalDao = (application as MindSpaceApplication).database.journalDao()

    // All entries as a StateFlow (an empty list until the database answers).
    val entries: StateFlow<List<JournalEntry>> = journalDao.allEntries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}
