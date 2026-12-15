package ie.tus.mindspace.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ie.tus.mindspace.data.MeditationType
import ie.tus.mindspace.ui.components.MindCard
import ie.tus.mindspace.ui.components.ScreenColumn

// Meditate tab: a suggestion based on today's mood, filter chips, and the list of meditations.
// Tapping a meditation calls onStart with its id to open the session screen.
@Composable
fun MeditateScreen(onStart: (String) -> Unit, viewModel: MeditateViewModel = viewModel()) {
    val todayMood by viewModel.todayMood.collectAsState()
    val suggestion = viewModel.suggestionFor(todayMood?.mood)

    ScreenColumn(title = "Meditate") {
        MindCard(title = "Suggested for you", modifier = Modifier.clickable { onStart(suggestion.id) }) {
            Text(suggestion.title, style = MaterialTheme.typography.titleLarge)
            Text(suggestion.description)
            Text("${suggestion.minutes} min · ${suggestion.type}", style = MaterialTheme.typography.bodySmall)
        }

        // The three filter chips. "All" is selected when selectedType is null.
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = viewModel.selectedType == null,
                onClick = { viewModel.selectedType = null },
                label = { Text("All") }
            )
            MeditationType.entries.forEach { type ->
                FilterChip(
                    selected = viewModel.selectedType == type,
                    onClick = { viewModel.selectedType = type },
                    label = { Text(type.name) }
                )
            }
        }

        viewModel.visibleMeditations().forEach { meditation ->
            MindCard(title = meditation.title, modifier = Modifier.clickable { onStart(meditation.id) }) {
                Text(meditation.description)
                Text("${meditation.minutes} min · ${meditation.type}", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
