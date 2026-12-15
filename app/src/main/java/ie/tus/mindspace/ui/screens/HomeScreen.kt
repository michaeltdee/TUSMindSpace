package ie.tus.mindspace.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ie.tus.mindspace.data.Mood
import ie.tus.mindspace.data.affirmations
import ie.tus.mindspace.ui.components.MindCard
import ie.tus.mindspace.ui.components.ScreenColumn
import java.time.LocalDate
import java.time.LocalTime

// Picks a greeting for the hour of the day (0–23): before 12 is morning, before 18 is afternoon,
// anything later is evening.
fun greetingFor(hour: Int): String {
    return when {
        hour < 12 -> "Good morning"
        hour < 18 -> "Good afternoon"
        else -> "Good evening"
    }
}

// Home tab: greeting, mood check-in, progress and today's affirmation.
// The mood comes from the database (through HomeViewModel); progress is still fixed for now.
@Composable
fun HomeScreen(viewModel: HomeViewModel = viewModel()) {
    // Today's mood from the database. collectAsState redraws the screen when it changes.
    val todayMood by viewModel.todayMood.collectAsState()
    // True while the student is picking a new mood after tapping "Change".
    var changingMood by remember { mutableStateOf(false) }
    val greeting = greetingFor(LocalTime.now().hour)
    // Same affirmation all day, a different one the next day (day of year 1–366, wrapped round the list).
    val affirmation = affirmations[LocalDate.now().dayOfYear % affirmations.size]

    ScreenColumn(title = greeting) {
        MindCard(title = "How are you feeling?") {
            val mood = todayMood
            if (mood == null || changingMood) {
                // No mood yet today (or changing it): show the five buttons.
                // FlowRow puts the buttons side by side and wraps onto a new line if they don't fit.
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Mood.entries.forEach { choice ->
                        OutlinedButton(onClick = {
                            viewModel.saveMood(choice)
                            changingMood = false
                        }) { Text(choice.name) }
                    }
                }
            } else {
                // A mood is saved for today: show it, with a button to pick again.
                Text("Today you feel: ${mood.mood}", style = MaterialTheme.typography.bodyLarge)
                TextButton(onClick = { changingMood = true }) { Text("Change") }
            }
        }

        MindCard(title = "Your progress") {
            Text("0-day streak")
            Text("0 minutes this week")
        }

        MindCard(title = "Today's affirmation") {
            Text(affirmation, style = MaterialTheme.typography.bodyLarge)
        }
    }
}
