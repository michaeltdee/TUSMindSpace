package ie.tus.mindspace.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ie.tus.mindspace.data.Mood
import ie.tus.mindspace.data.affirmations
import ie.tus.mindspace.ui.components.MindCard
import ie.tus.mindspace.ui.components.ScreenColumn
import ie.tus.mindspace.util.dateOf
import ie.tus.mindspace.util.minutesThisWeek
import ie.tus.mindspace.util.streakFrom
import java.time.LocalDate
import java.time.LocalTime

// Picks a greeting for the hour of the day (0â€“23): before 12 is morning, before 18 is afternoon,
// anything later is evening.
fun greetingFor(hour: Int): String {
    return when {
        hour < 12 -> "Good morning"
        hour < 18 -> "Good afternoon"
        else -> "Good evening"
    }
}

// Home tab: greeting, mood check-in, progress, today's affirmation and a Contact Us card.
// The mood and the progress come from the database (through HomeViewModel).
// onContact opens the Contact Us screen.
@Composable
fun HomeScreen(onContact: () -> Unit, viewModel: HomeViewModel = viewModel()) {
    // Today's mood from the database. collectAsState redraws the screen when it changes.
    val todayMood by viewModel.todayMood.collectAsState()
    val sessions by viewModel.sessions.collectAsState()
    // Work out the progress numbers from the saved sessions (see util/Streak.kt).
    val streak = streakFrom(sessions.map { dateOf(it.completedAt) }, LocalDate.now())
    val minutes = minutesThisWeek(sessions, LocalDate.now())
    val greeting = greetingFor(LocalTime.now().hour)
    // Same affirmation all day, a different one the next day (day of year 1–366, wrapped round the list).
    val affirmation = affirmations[LocalDate.now().dayOfYear % affirmations.size]

    // BoxWithConstraints tells us how much width we have (maxWidth).
    // At 600dp or more (tablets, phones in landscape) the cards go in two columns side by side.
    BoxWithConstraints {
        val twoColumns = maxWidth >= 600.dp

        ScreenColumn(title = greeting) {
            if (twoColumns) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    // weight(1f) makes the two columns share the width equally.
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        MoodCard(todayMood?.mood, onSaveMood = { viewModel.saveMood(it) })
                        ProgressCard(streak, minutes)
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        AffirmationCard(affirmation)
                        ContactCard(onContact)
                    }
                }
            } else {
                MoodCard(todayMood?.mood, onSaveMood = { viewModel.saveMood(it) })
                ProgressCard(streak, minutes)
                AffirmationCard(affirmation)
                ContactCard(onContact)
            }
        }
    }
}

// "How are you feeling?": the five mood buttons, or today's mood with a Change button.
// todayMood is the name of today's mood, or null if none was logged yet.
@Composable
private fun MoodCard(todayMood: String?, onSaveMood: (Mood) -> Unit) {
    // True while the student is picking a new mood after tapping "Change".
    var changingMood by remember { mutableStateOf(false) }

    MindCard(title = "How are you feeling?") {
        if (todayMood == null || changingMood) {
            // No mood yet today (or changing it): show the five buttons.
            // FlowRow puts the buttons side by side and wraps onto a new line if they don't fit.
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Mood.entries.forEach { choice ->
                    OutlinedButton(onClick = {
                        onSaveMood(choice)
                        changingMood = false
                    }) { Text(choice.name) }
                }
            }
        } else {
            // A mood is saved for today: show it, with a button to pick again.
            Text("Today you feel: $todayMood", style = MaterialTheme.typography.bodyLarge)
            TextButton(onClick = { changingMood = true }) { Text("Change") }
        }
    }
}

// "Your progress": the streak and the minutes meditated this week.
@Composable
private fun ProgressCard(streak: Int, minutes: Int) {
    MindCard(title = "Your progress") {
        Text("$streak-day streak")
        Text("$minutes minutes this week")
    }
}

// "Today's affirmation".
@Composable
private fun AffirmationCard(affirmation: String) {
    MindCard(title = "Today's affirmation") {
        Text(affirmation, style = MaterialTheme.typography.bodyLarge)
    }
}

// "Need to talk to someone?" with a button to the Contact Us screen.
@Composable
private fun ContactCard(onContact: () -> Unit) {
    MindCard(title = "Need to talk to someone?") {
        Text("TUS Student Support is here to help.")
        OutlinedButton(onClick = onContact) { Text("Contact Us") }
    }
}
