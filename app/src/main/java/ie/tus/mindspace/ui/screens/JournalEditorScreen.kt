package ie.tus.mindspace.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ie.tus.mindspace.ui.components.MindCard
import ie.tus.mindspace.ui.components.ScreenColumn

// Screen for writing a new journal entry or editing an existing one.
// onDone is called after saving or deleting, to go back to the list.
@Composable
fun JournalEditorScreen(onDone: () -> Unit, viewModel: JournalEditorViewModel = viewModel()) {
    val todayMood by viewModel.todayMood.collectAsState()
    // True while the "Are you sure?" dialog is showing.
    var showDeleteDialog by remember { mutableStateOf(false) }
    val isNewEntry = viewModel.existingEntry == null

    ScreenColumn(title = if (isNewEntry) "New entry" else "Edit entry") {
        // Only shown if a mood was logged today.
        todayMood?.let { mood ->
            MindCard(title = "Today's mood") {
                Text("Today you feel: ${mood.mood}")
            }
        }

        OutlinedTextField(
            value = viewModel.title,
            onValueChange = { viewModel.title = it },
            label = { Text("Title") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = viewModel.body,
            onValueChange = { viewModel.body = it },
            label = { Text("Write your thoughts…") },
            minLines = 6,
            modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // Save is only enabled once there is a title, so the list never shows a blank title.
            Button(onClick = { viewModel.save(onDone) }, enabled = viewModel.title.isNotBlank()) {
                Text("Save")
            }
            // There is nothing to delete for a new entry, so the button only shows when editing.
            if (!isNewEntry) {
                OutlinedButton(onClick = { showDeleteDialog = true }) { Text("Delete") }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete entry?") },
            text = { Text("Are you sure? This can't be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    viewModel.delete(onDone)
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }
}
