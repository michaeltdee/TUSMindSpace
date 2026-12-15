package ie.tus.mindspace

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ie.tus.mindspace.ui.navigation.MindSpaceApp
import ie.tus.mindspace.ui.theme.TusMindSpaceTheme

// The app's only Activity. It just sets the Compose content; all screens are drawn by Compose.
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge() // draw behind the system bars; the layout adds padding where needed
        setContent {
            TusMindSpaceTheme {
                MindSpaceApp()
            }
        }
    }
}
