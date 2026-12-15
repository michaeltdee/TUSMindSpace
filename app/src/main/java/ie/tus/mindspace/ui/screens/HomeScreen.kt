package ie.tus.mindspace.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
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
// For now everything is fake/fixed data; the database comes in later steps.
@Composable
fun HomeScreen() {
    val greeting = greetingFor(LocalTime.now().hour)
    // Same affirmation all day, a different one the next day (day of year 1–366, wrapped round the list).
    val affirmation = affirmations[LocalDate.now().dayOfYear % affirmations.size]

    ScreenColumn(title = greeting) {
        MindCard(title = "How are you feeling?") {
            // FlowRow puts the buttons side by side and wraps onto a new line if they don't fit.
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Great", "Good", "Okay", "Low", "Anxious").forEach { mood ->
                    OutlinedButton(onClick = { /* does nothing yet */ }) { Text(mood) }
                }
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
