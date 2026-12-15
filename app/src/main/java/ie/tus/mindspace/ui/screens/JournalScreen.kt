package ie.tus.mindspace.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ie.tus.mindspace.ui.components.MindCard
import ie.tus.mindspace.ui.components.ScreenColumn
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

// Turns epoch millis into a short readable date, e.g. "15 Dec 2026".
fun formatDate(millis: Long): String {
    val date = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
    return date.format(DateTimeFormatter.ofPattern("d MMM yyyy"))
}

// Journal tab: a search box, a list of entries (title, first line, date) and a + button to write a new one.
// Tapping an entry calls onOpenEntry with its id so it can be edited.
@Composable
fun JournalScreen(
    onNewEntry: () -> Unit,
    onOpenEntry: (String) -> Unit,
    viewModel: JournalViewModel = viewModel()
) {
    val entries by viewModel.entries.collectAsState()
    // Only the entries that match the search box (all of them when it is empty).
    val shownEntries = viewModel.matchingEntries(entries)

    // A Box lets the + button float on top of the list, in the bottom-right corner.
    Box(modifier = Modifier.fillMaxSize()) {
        ScreenColumn(title = "Journal") {
            OutlinedTextField(
                value = viewModel.searchText,
                onValueChange = { viewModel.searchText = it },
                label = { Text("Search") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (entries.isEmpty()) {
                Text("No entries yet. Tap + to write your first one.")
            } else if (shownEntries.isEmpty()) {
                Text("No entries match \"${viewModel.searchText}\".")
            }
            shownEntries.forEach { entry ->
                MindCard(title = entry.title, modifier = Modifier.clickable { onOpenEntry(entry.id) }) {
                    // Only the first line of the body, cut off with "…" if it is too long.
                    Text(entry.body.lines().first(), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(formatDate(entry.createdAt), style = MaterialTheme.typography.bodySmall)
                }
            }
            // Empty space at the end so the + button never covers the last entry.
            Spacer(modifier = Modifier.height(64.dp))
        }

        FloatingActionButton(
            onClick = onNewEntry,
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        ) {
            Icon(Icons.Filled.Add, contentDescription = "New entry")
        }
    }
}
