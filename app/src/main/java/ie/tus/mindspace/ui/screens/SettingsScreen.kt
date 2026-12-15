package ie.tus.mindspace.ui.screens

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import ie.tus.mindspace.data.AppSettings
import ie.tus.mindspace.sync.CloudSync
import ie.tus.mindspace.ui.components.MindCard
import ie.tus.mindspace.ui.components.ScreenColumn

// Settings tab: the daily reminder (on/off and time), a test notification button,
// the cloud backup status, and a link to the Contact Us screen (onContact).
// @OptIn: Material 3 still marks TimePicker as "experimental" (its API may change), so we must say we accept that.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(onContact: () -> Unit, viewModel: SettingsViewModel = viewModel()) {
    // The saved settings, or the defaults if nothing is saved yet.
    val settings = viewModel.settings.collectAsState().value ?: AppSettings()
    // True while the time picker dialog is showing.
    var showTimePicker by remember { mutableStateOf(false) }

    ScreenColumn(title = "Settings") {
        MindCard(title = "Daily reminder") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Remind me every day", modifier = Modifier.weight(1f))
                Switch(
                    checked = settings.reminderEnabled,
                    onCheckedChange = { viewModel.setReminderEnabled(it) }
                )
            }
            Text("Time: ${formatTimer(settings.reminderHour * 60 + settings.reminderMinute)}")
            OutlinedButton(onClick = { showTimePicker = true }) { Text("Change time") }
        }

        MindCard(title = "Notifications") {
            Text("Check that reminders work on this phone.")
            Button(onClick = { viewModel.sendTestReminder() }) { Text("Send test reminder") }
        }

        MindCard(title = "Cloud backup") {
            Text(CloudSync.status)
            // Only possible when Firebase is set up; disabled while a sync is running.
            Button(
                onClick = { viewModel.syncNow() },
                enabled = CloudSync.isConfigured() && viewModel.syncMessage != "Syncing…"
            ) { Text("Sync now") }
            if (viewModel.syncMessage.isNotEmpty()) {
                Text(viewModel.syncMessage)
            }
        }

        MindCard(title = "Help") {
            TextButton(onClick = onContact) { Text("Contact Us") }
        }
    }

    if (showTimePicker) {
        // Remembers the hour and minute being picked, starting from the saved time.
        val timePickerState = rememberTimePickerState(
            initialHour = settings.reminderHour,
            initialMinute = settings.reminderMinute,
            is24Hour = true
        )
        // TimePickerDialog is a dialog made for the TimePicker: it is wide enough for the
        // sideways clock layout used in landscape, so nothing gets cut off.
        TimePickerDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Reminder time") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.setReminderTime(timePickerState.hour, timePickerState.minute)
                    showTimePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
            }
        ) {
            TimePicker(state = timePickerState)
        }
    }
}
