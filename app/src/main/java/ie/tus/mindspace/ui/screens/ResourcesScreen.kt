package ie.tus.mindspace.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberUpdatedMarkerState
import ie.tus.mindspace.BuildConfig
import ie.tus.mindspace.data.Campus
import ie.tus.mindspace.data.Resource
import ie.tus.mindspace.data.ResourceType
import ie.tus.mindspace.data.campuses
import ie.tus.mindspace.ui.components.MindCard
import ie.tus.mindspace.ui.components.ScreenColumn

// True if a Maps API key was put in local.properties. Without one, maps can't load,
// so we show a "Map unavailable" card instead and the rest of the app still works.
val mapsAvailable = BuildConfig.MAPS_API_KEY.isNotBlank()

// Shown instead of a map when there is no Maps API key.
@Composable
fun MapUnavailableCard() {
    MindCard(title = "Map unavailable – see README") {
        Text("Add MAPS_API_KEY to local.properties to show the map.")
    }
}

// A Google Map centred on the campus, with a marker for each resource:
// green for services, blue (azure) for events. Tapping a marker shows its name and description;
// tapping that info window calls onOpenResource to open the detail screen.
@Composable
fun ResourcesMap(campus: Campus, resources: List<Resource>, onOpenResource: (String) -> Unit) {
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(campus.latitude, campus.longitude), 15f)
    }
    // When a different campus is selected, move the map smoothly to it.
    LaunchedEffect(campus) {
        cameraPositionState.animate(CameraUpdateFactory.newLatLng(LatLng(campus.latitude, campus.longitude)))
    }

    GoogleMap(
        modifier = Modifier.fillMaxWidth().height(250.dp),
        cameraPositionState = cameraPositionState
    ) {
        resources.forEach { resource ->
            val hue = if (resource.type == ResourceType.Service) BitmapDescriptorFactory.HUE_GREEN else BitmapDescriptorFactory.HUE_AZURE
            Marker(
                state = rememberUpdatedMarkerState(position = LatLng(resource.latitude, resource.longitude)),
                title = resource.name,
                snippet = resource.description, // shown under the title in the info window
                icon = BitmapDescriptorFactory.defaultMarker(hue),
                onInfoWindowClick = { onOpenResource(resource.id) }
            )
        }
    }
}

// Resources tab: campus chips, Service/Event chips, a map, the matching resources, and a Contact Us button.
// Tapping a resource (in the list or on the map) calls onOpenResource with its id.
@Composable
fun ResourcesScreen(
    onContact: () -> Unit,
    onOpenResource: (String) -> Unit,
    viewModel: ResourcesViewModel = viewModel()
) {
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

        if (mapsAvailable) {
            ResourcesMap(campus = viewModel.selectedCampus, resources = visibleResources, onOpenResource = onOpenResource)
        } else {
            MapUnavailableCard()
        }

        if (visibleResources.isEmpty()) {
            Text("Nothing listed here yet.")
        }
        visibleResources.forEach { resource ->
            MindCard(title = resource.name, modifier = Modifier.clickable { onOpenResource(resource.id) }) {
                Text(resource.description)
                Text("${resource.type} Â· ${resource.campus}", style = MaterialTheme.typography.bodySmall)
            }
        }

        OutlinedButton(onClick = onContact, modifier = Modifier.fillMaxWidth()) { Text("Contact Us") }
    }
}
