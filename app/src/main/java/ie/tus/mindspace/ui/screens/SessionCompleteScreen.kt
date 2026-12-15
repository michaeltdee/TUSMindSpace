package ie.tus.mindspace.ui.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import ie.tus.mindspace.ui.components.MindCard
import ie.tus.mindspace.ui.components.ScreenColumn
import ie.tus.mindspace.util.dateOf
import ie.tus.mindspace.util.minutesThisWeek
import ie.tus.mindspace.util.streakFrom
import java.time.LocalDate

// Shown after a saved session: minutes done, the updated streak and weekly minutes,
// and two buttons for what to do next. It re-uses HomeViewModel for the sessions list.
@Composable
fun SessionCompleteScreen(
    seconds: Int,
    onReflect: () -> Unit,
    onBackToHome: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val sessions by viewModel.sessions.collectAsState()
    val streak = streakFrom(sessions.map { dateOf(it.completedAt) }, LocalDate.now())
    val minutes = minutesThisWeek(sessions, LocalDate.now())

    ScreenColumn(title = "Session complete") {
        MindCard(title = "Well done") {
            Text("You meditated for ${seconds / 60} min.", style = MaterialTheme.typography.bodyLarge)
        }
        MindCard(title = "Your progress") {
            Text("$streak-day streak")
            Text("$minutes minutes this week")
        }
        Button(onClick = onReflect, modifier = Modifier.fillMaxWidth()) {
            Text("Reflect in your journal")
        }
        OutlinedButton(onClick = onBackToHome, modifier = Modifier.fillMaxWidth()) {
            Text("Back to Home")
        }
    }
}
