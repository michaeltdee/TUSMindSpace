package ie.tus.mindspace.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ie.tus.mindspace.data.ResourceType
import ie.tus.mindspace.data.campuses
import ie.tus.mindspace.ui.components.MindCard
import ie.tus.mindspace.ui.components.ScreenColumn

// Resources tab: campus chips, Service/Event chips, the matching resources, and a Contact Us button.
@Composable
fun ResourcesScreen(onContact: () -> Unit, viewModel: ResourcesViewModel = viewModel()) {
    val visibleResources = viewModel.visibleResources()

    ScreenColumn(title = "Resources") {
        // One chip per campus; exactly one is selected.
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            campuses.forEach { campus ->
                FilterChip(
                    selected = viewModel.selectedCampus == campus,
                    onClick = { viewModel.selectedCampus = campus },
                    label = { Text(campus.name) }
                )
            }
        }

        // All / Service / Event. "All" is selected when selectedType is null.
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = viewModel.selectedType == null,
                onClick = { viewModel.selectedType = null },
                label = { Text("All") }
            )
            ResourceType.entries.forEach { type ->
                FilterChip(
                    selected = viewModel.selectedType == type,
                    onClick = { viewModel.selectedType = type },
                    label = { Text(type.name) }
                )
            }
        }

        if (visibleResources.isEmpty()) {
            Text("Nothing listed here yet.")
        }
        visibleResources.forEach { resource ->
            MindCard(title = resource.name) {
                Text(resource.description)
                Text("${resource.type} · ${resource.campus}", style = MaterialTheme.typography.bodySmall)
            }
        }

        OutlinedButton(onClick = onContact, modifier = Modifier.fillMaxWidth()) { Text("Contact Us") }
    }
}
