package ie.tus.mindspace.ui.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import ie.tus.mindspace.data.Resource
import ie.tus.mindspace.data.ResourceType
import ie.tus.mindspace.data.campuses
import ie.tus.mindspace.data.resources

// Holds the Resources tab's filters. The resources are fixed content (data/Content.kt), so this
// ViewModel doesn't need the database: a plain ViewModel is enough.
class ResourcesViewModel : ViewModel() {
    // The selected campus chip (one is always selected; starts with the first campus).
    var selectedCampus by mutableStateOf(campuses.first())

    // The selected type chip: Service, Event, or null for "All".
    var selectedType by mutableStateOf<ResourceType?>(null)

    // The resources on the selected campus that match the selected type.
    fun visibleResources(): List<Resource> {
        return resources.filter { resource ->
            resource.campus == selectedCampus.name && (selectedType == null || resource.type == selectedType)
        }
    }
}
