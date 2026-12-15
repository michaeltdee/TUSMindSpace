package ie.tus.mindspace.sync

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

// Everything to do with Firebase (the optional cloud backup) lives here.
// Firebase only works if app/google-services.json was added; otherwise everything says "Not configured".
object CloudSync {
    // Shown in the Settings "Cloud backup" card: "Not configured", "Signing in…", "Signed in" or an error.
    // It is Compose state, so the card updates by itself when it changes.
    var status by mutableStateOf("Not configured")
        private set

    // True if Firebase was set up (FirebaseApp is created automatically when google-services.json exists).
    fun isConfigured(): Boolean {
        return try {
            FirebaseApp.getInstance()
            true
        } catch (e: IllegalStateException) {
            false // getInstance() throws this when Firebase was never initialised
        }
    }

    // Signs in anonymously (no sign-in screen) if not already signed in. Firebase remembers the
    // anonymous user on this phone, so the same user id is used every time the app starts.
    suspend fun signIn() {
        if (!isConfigured()) {
            status = "Not configured"
            return
        }
        val auth = FirebaseAuth.getInstance()
        try {
            if (auth.currentUser == null) {
                status = "Signing in…"
                auth.signInAnonymously().await() // await() waits for Firebase without freezing the screen
            }
            status = "Signed in"
        } catch (e: Exception) {
            status = "Sign-in failed: ${e.message}"
        }
    }
}
