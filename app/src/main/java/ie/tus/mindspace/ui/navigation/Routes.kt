package ie.tus.mindspace.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

// Every route (screen name) in the app, in one place so they are never mistyped.
object Routes {
    const val HOME = "home"
    const val MEDITATE = "meditate"
    const val JOURNAL = "journal"
    const val RESOURCES = "resources"
    const val SETTINGS = "settings"
    const val CONTACT = "contact"
    const val RESOURCE = "resource/{id}"             // details of one resource; {id} is filled in
    const val JOURNAL_NEW = "journal/edit"           // editor for a new entry (no id)
    const val JOURNAL_EDIT = "journal/edit/{id}"     // editor for an existing entry; {id} is filled in
    const val SESSION = "session/{meditationId}"     // a meditation session; {meditationId} is filled in
    const val COMPLETE = "complete/{seconds}"        // "Session complete"; {seconds} is how long it was
}

// One tab in the bottom bar / side rail: the route (screen name) it opens, its label and icon.
data class Tab(val route: String, val label: String, val icon: ImageVector)

// The five main tabs, in the order they are shown. The first one is the start screen.
val tabs = listOf(
    Tab(Routes.HOME, "Home", Icons.Filled.Home),
    Tab(Routes.MEDITATE, "Meditate", Icons.Filled.Favorite),
    Tab(Routes.JOURNAL, "Journal", Icons.Filled.Edit),
    Tab(Routes.RESOURCES, "Resources", Icons.Filled.LocationOn),
    Tab(Routes.SETTINGS, "Settings", Icons.Filled.Settings)
)
