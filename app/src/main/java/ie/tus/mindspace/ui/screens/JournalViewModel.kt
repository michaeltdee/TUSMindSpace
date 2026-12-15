package ie.tus.mindspace.ui.screens

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import ie.tus.mindspace.MindSpaceApplication
import ie.tus.mindspace.data.JournalEntry
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

// Holds the Journal tab's data: every journal entry from the database, newest first,
// and the text typed in the search box.
class JournalViewModel(application: Application) : AndroidViewModel(application) {
    private val journalDao = (application as MindSpaceApplication).database.journalDao()

    // All entries as a StateFlow (an empty list until the database answers).
    val entries: StateFlow<List<JournalEntry>> = journalDao.allEntries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // What is typed in the search box.
    var searchText by mutableStateOf("")

    // The entries whose title or body contains the search text (ignoring upper/lower case).
    // Plain Kotlin filtering in memory: fine because a journal only has a small number of entries.
    fun matchingEntries(allEntries: List<JournalEntry>): List<JournalEntry> {
        if (searchText.isBlank()) return allEntries
        return allEntries.filter { entry ->
            entry.title.contains(searchText, ignoreCase = true) ||
                entry.body.contains(searchText, ignoreCase = true)
        }
    }
}
