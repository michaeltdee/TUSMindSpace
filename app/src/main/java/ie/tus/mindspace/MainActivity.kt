package ie.tus.mindspace

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import ie.tus.mindspace.sync.CloudSync
import ie.tus.mindspace.ui.navigation.MindSpaceApp
import ie.tus.mindspace.ui.theme.TusMindSpaceTheme
import kotlinx.coroutines.launch

// The app's only Activity. It just sets the Compose content; all screens are drawn by Compose.
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge() // draw behind the system bars; the layout adds padding where needed
        // Android 13+ needs the user's permission to show notifications. This shows the system's
        // "Allow notifications?" pop-up (Android only shows it if the answer isn't known yet).
        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 0)
        }
        // Sign in to Firebase in the background (only if Firebase is set up).
        if (CloudSync.isConfigured()) {
            lifecycleScope.launch { CloudSync.signIn() }
        }
        setContent {
            TusMindSpaceTheme {
                MindSpaceApp()
            }
        }
    }
}
