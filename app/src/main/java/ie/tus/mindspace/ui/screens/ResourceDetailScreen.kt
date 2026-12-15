package ie.tus.mindspace.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberUpdatedMarkerState
import ie.tus.mindspace.data.Resource
import ie.tus.mindspace.ui.components.MindCard
import ie.tus.mindspace.ui.components.ScreenColumn

// Details of one resource: name, type, campus, description, a small map, and a
// "Get directions" button that opens Google Maps (or another maps app) at its location.
@Composable
fun ResourceDetailScreen(resource: Resource) {
    val context = LocalContext.current
    val location = LatLng(resource.latitude, resource.longitude)

    ScreenColumn(title = resource.name) {
        MindCard(title = "${resource.type} · ${resource.campus}") {
            Text(resource.description, style = MaterialTheme.typography.bodyLarge)
        }

        if (mapsAvailable) {
            // A small map that can't be moved or zoomed: it just shows where the resource is.
            GoogleMap(
                modifier = Modifier.fillMaxWidth().height(180.dp),
                cameraPositionState = rememberCameraPositionState {
                    position = CameraPosition.fromLatLngZoom(location, 15f)
                },
                uiSettings = MapUiSettings(
                    scrollGesturesEnabled = false,
                    zoomGesturesEnabled = false,
                    rotationGesturesEnabled = false,
                    tiltGesturesEnabled = false,
                    zoomControlsEnabled = false,
                    mapToolbarEnabled = false
                )
            ) {
                Marker(state = rememberUpdatedMarkerState(position = location), title = resource.name)
            }
        } else {
            MapUnavailableCard()
        }

        // A "geo:" Intent asks Android to open a maps app. "q=lat,lng(name)" puts a labelled pin
        // at the location, and the maps app offers directions to it from there.
        Button(
            onClick = {
                val uri = Uri.parse("geo:0,0?q=${resource.latitude},${resource.longitude}(${Uri.encode(resource.name)})")
                openOtherApp(context, Intent(Intent.ACTION_VIEW, uri))
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Get directions") }
    }
}
