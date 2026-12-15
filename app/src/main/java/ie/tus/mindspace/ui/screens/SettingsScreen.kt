package ie.tus.mindspace.ui.screens

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import ie.tus.mindspace.ui.components.MindCard
import ie.tus.mindspace.ui.components.ScreenColumn

// Settings tab: notification settings.
@Composable
fun SettingsScreen(viewModel: SettingsViewModel = viewModel()) {
    ScreenColumn(title = "Settings") {
        MindCard(title = "Notifications") {
            Text("Check that reminders work on this phone.")
            Button(onClick = { viewModel.sendTestReminder() }) { Text("Send test reminder") }
        }
    }
}
