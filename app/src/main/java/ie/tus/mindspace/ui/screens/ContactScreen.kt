package ie.tus.mindspace.ui.screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import ie.tus.mindspace.data.SupportContacts
import ie.tus.mindspace.ui.components.MindCard
import ie.tus.mindspace.ui.components.ScreenColumn

// Opens another app (the phone dialler or an email app) with an Intent.
// If the phone has no app that can handle it (e.g. no email app), show a short message instead of crashing.
fun openOtherApp(context: Context, intent: Intent) {
    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "No app found to do this", Toast.LENGTH_SHORT).show()
    }
}

// Contact Us: buttons to call Student Support, call emergency services, or email Student Support.
// ACTION_DIAL only opens the dialler with the number typed in; the user still presses Call,
// so the app needs no phone permission.
@Composable
fun ContactScreen() {
    val context = LocalContext.current

    ScreenColumn(title = "Contact Us") {
        MindCard(title = "Student Support") {
            Text("Phone: ${SupportContacts.PHONE}")
            Text("Hours: ${SupportContacts.HOURS}")
            Text("Email: ${SupportContacts.EMAIL}")
        }

        Button(
            onClick = { openOtherApp(context, Intent(Intent.ACTION_DIAL, Uri.parse("tel:${SupportContacts.PHONE}"))) },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Call Student Support") }

        // mailto: tells Android to open an email app with the "To" address filled in.
        OutlinedButton(
            onClick = { openOtherApp(context, Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${SupportContacts.EMAIL}"))) },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Email Student Support") }

        MindCard(title = "In an emergency") {
            Text("If you or someone else is in danger, call ${SupportContacts.EMERGENCY}.")
            Button(
                onClick = { openOtherApp(context, Intent(Intent.ACTION_DIAL, Uri.parse("tel:${SupportContacts.EMERGENCY}"))) },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Emergency ${SupportContacts.EMERGENCY}") }
        }
    }
}
