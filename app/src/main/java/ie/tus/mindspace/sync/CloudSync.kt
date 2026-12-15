package ie.tus.mindspace.sync

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import ie.tus.mindspace.data.JournalEntry
import ie.tus.mindspace.data.MeditationSession
import ie.tus.mindspace.data.MoodLog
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

    // --- Uploads ---
    // Room is the source of truth: screens save to Room first, then call these to copy the row
    // to Firestore. If Firebase isn't set up, or nobody is signed in, they do nothing.
    // Firestore keeps the write in its own offline queue and sends it when there is internet;
    // if it finally fails we only log it, because the data is already safe in Room.

    // Copies one mood to users/{uid}/moods/{id}.
    fun uploadMood(mood: MoodLog) {
        val document = userDocument("moods", mood.id) ?: return
        val data = mapOf("id" to mood.id, "mood" to mood.mood, "createdAt" to mood.createdAt)
        document.set(data).addOnFailureListener { e -> Log.w(TAG, "Mood upload failed", e) }
    }

    // Copies one journal entry to users/{uid}/journal/{id}.
    fun uploadJournalEntry(entry: JournalEntry) {
        val document = userDocument("journal", entry.id) ?: return
        val data = mapOf(
            "id" to entry.id,
            "title" to entry.title,
            "body" to entry.body,
            "createdAt" to entry.createdAt,
            "updatedAt" to entry.updatedAt
        )
        document.set(data).addOnFailureListener { e -> Log.w(TAG, "Journal upload failed", e) }
    }

    // Deletes a journal entry's copy from users/{uid}/journal/{id}.
    fun deleteJournalEntry(id: String) {
        val document = userDocument("journal", id) ?: return
        document.delete().addOnFailureListener { e -> Log.w(TAG, "Journal delete failed", e) }
    }

    // Copies one finished meditation session to users/{uid}/sessions/{id}.
    fun uploadSession(session: MeditationSession) {
        val document = userDocument("sessions", session.id) ?: return
        val data = mapOf(
            "id" to session.id,
            "meditationId" to session.meditationId,
            "title" to session.title,
            "seconds" to session.seconds,
            "completedAt" to session.completedAt
        )
        document.set(data).addOnFailureListener { e -> Log.w(TAG, "Session upload failed", e) }
    }

    // The Firestore document users/{uid}/{collection}/{id}, or null if Firebase isn't set up
    // or nobody is signed in yet. Each row keeps the same id in Room and in Firestore.
    private fun userDocument(collection: String, id: String): DocumentReference? {
        if (!isConfigured()) return null
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return null
        return FirebaseFirestore.getInstance()
            .collection("users").document(uid)
            .collection(collection).document(id)
    }

    // The tag used for log messages (visible in Android Studio's Logcat).
    private const val TAG = "CloudSync"
}
