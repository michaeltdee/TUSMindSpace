package ie.tus.mindspace.ui.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ie.tus.mindspace.ui.components.MindCard
import ie.tus.mindspace.ui.components.ScreenColumn

// Shown after a saved session: how many minutes were done, and two buttons for what to do next.
@Composable
fun SessionCompleteScreen(seconds: Int, onReflect: () -> Unit, onBackToHome: () -> Unit) {
    ScreenColumn(title = "Session complete") {
        MindCard(title = "Well done") {
            Text("You meditated for ${seconds / 60} min.", style = MaterialTheme.typography.bodyLarge)
        }
        Button(onClick = onReflect, modifier = Modifier.fillMaxWidth()) {
            Text("Reflect in your journal")
        }
        OutlinedButton(onClick = onBackToHome, modifier = Modifier.fillMaxWidth()) {
            Text("Back to Home")
        }
    }
}
