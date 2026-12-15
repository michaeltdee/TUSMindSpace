package ie.tus.mindspace.ui.navigation

import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import ie.tus.mindspace.data.resources
import ie.tus.mindspace.ui.screens.ContactScreen
import ie.tus.mindspace.ui.screens.HomeScreen
import ie.tus.mindspace.ui.screens.JournalEditorScreen
import ie.tus.mindspace.ui.screens.JournalScreen
import ie.tus.mindspace.ui.screens.MeditateScreen
import ie.tus.mindspace.ui.screens.ResourceDetailScreen
import ie.tus.mindspace.ui.screens.ResourcesScreen
import ie.tus.mindspace.ui.screens.SessionCompleteScreen
import ie.tus.mindspace.ui.screens.SessionScreen
import ie.tus.mindspace.ui.screens.SettingsScreen

// The whole app's layout: the tab bar (or side rail) plus the screen for the current route.
// NavigationSuiteScaffold picks a bottom bar on phones and a side rail on tablets/landscape.
@Composable
fun MindSpaceApp() {
    // The navController remembers which screen is open and the back stack.
    val navController = rememberNavController()
    // The current route, so the matching tab can be highlighted.
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    // Side rail when the window is at least 600dp wide (tablets, and phones in landscape, where
    // a bottom bar would waste the little height there is); bottom bar otherwise.
    val navigationType = if (LocalConfiguration.current.screenWidthDp >= 600) {
        NavigationSuiteType.NavigationRail
    } else {
        NavigationSuiteType.NavigationBar
    }

    NavigationSuiteScaffold(
        layoutType = navigationType,
        navigationSuiteItems = {
            tabs.forEach { tab ->
                item(
                    selected = currentRoute == tab.route,
                    onClick = {
                        navController.navigate(tab.route) {
                            // Don't pile up screens when switching tabs: go back to the start
                            // screen first, and don't open the same tab twice.
                            popUpTo(navController.graph.findStartDestination().id)
                            launchSingleTop = true
                        }
                    },
                    icon = { Icon(tab.icon, contentDescription = null) },
                    label = { Text(tab.label) }
                )
            }
        }
    ) {
        // The NavHost swaps in the screen that matches the current route.
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.statusBarsPadding() // keep content below the status bar
        ) {
            composable(Routes.HOME) { HomeScreen(onContact = { navController.navigate(Routes.CONTACT) }) }
            composable(Routes.MEDITATE) {
                MeditateScreen(onStart = { id -> navController.navigate("session/$id") })
            }
            composable(Routes.JOURNAL) {
                JournalScreen(
                    onNewEntry = { navController.navigate(Routes.JOURNAL_NEW) },
                    onOpenEntry = { id -> navController.navigate("journal/edit/$id") }
                )
            }
            composable(Routes.RESOURCES) {
                ResourcesScreen(
                    onContact = { navController.navigate(Routes.CONTACT) },
                    onOpenResource = { id -> navController.navigate("resource/$id") }
                )
            }
            composable(Routes.SETTINGS) { SettingsScreen(onContact = { navController.navigate(Routes.CONTACT) }) }
            composable(Routes.CONTACT) { ContactScreen() }
            composable(Routes.RESOURCE) { backStackEntry ->
                // Find the resource whose id is in the route (ids come from our own list, so it exists).
                val id = backStackEntry.arguments?.getString("id")
                ResourceDetailScreen(resource = resources.first { it.id == id })
            }
            // Both journal routes show the same editor. Its ViewModel reads the {id} (if any)
            // from the route: no id means a new entry. popBackStack() goes back to the list.
            composable(Routes.JOURNAL_NEW) { JournalEditorScreen(onDone = { navController.popBackStack() }) }
            composable(Routes.JOURNAL_EDIT) { JournalEditorScreen(onDone = { navController.popBackStack() }) }
            composable(Routes.SESSION) {
                SessionScreen(
                    onComplete = { seconds ->
                        // Open "Session complete" and remove the finished session from the back
                        // stack, so pressing Back doesn't return to it.
                        navController.navigate("complete/$seconds") {
                            popUpTo(Routes.SESSION) { inclusive = true }
                        }
                    },
                    onEnd = { navController.popBackStack() }
                )
            }
            composable(Routes.COMPLETE) { backStackEntry ->
                // Read {seconds} from the route (route arguments arrive as text).
                val seconds = backStackEntry.arguments?.getString("seconds")?.toInt() ?: 0
                SessionCompleteScreen(
                    seconds = seconds,
                    onReflect = { navController.navigate(Routes.JOURNAL_NEW) },
                    onBackToHome = { navController.popBackStack(Routes.HOME, inclusive = false) }
                )
            }
        }
    }
}
