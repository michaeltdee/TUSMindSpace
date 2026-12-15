package ie.tus.mindspace.sync

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import ie.tus.mindspace.data.AppDatabase
import ie.tus.mindspace.data.JournalEntry
import ie.tus.mindspace.data.MeditationSession
import ie.tus.mindspace.data.MoodLog
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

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
        document.set(moodData(mood)).addOnFailureListener { e -> Log.w(TAG, "Mood upload failed", e) }
    }

    // Copies one journal entry to users/{uid}/journal/{id}.
    fun uploadJournalEntry(entry: JournalEntry) {
        val document = userDocument("journal", entry.id) ?: return
        document.set(journalData(entry)).addOnFailureListener { e -> Log.w(TAG, "Journal upload failed", e) }
    }

    // Deletes a journal entry's copy from users/{uid}/journal/{id}.
    fun deleteJournalEntry(id: String) {
        val document = userDocument("journal", id) ?: return
        document.delete().addOnFailureListener { e -> Log.w(TAG, "Journal delete failed", e) }
    }

    // Copies one finished meditation session to users/{uid}/sessions/{id}.
    fun uploadSession(session: MeditationSession) {
        val document = userDocument("sessions", session.id) ?: return
        document.set(sessionData(session)).addOnFailureListener { e -> Log.w(TAG, "Session upload failed", e) }
    }

    // The fields stored in Firestore for each kind of row (the same names as in Room).
    private fun moodData(mood: MoodLog) = mapOf("id" to mood.id, "mood" to mood.mood, "createdAt" to mood.createdAt)

    private fun journalData(entry: JournalEntry) = mapOf(
        "id" to entry.id,
        "title" to entry.title,
        "body" to entry.body,
        "createdAt" to entry.createdAt,
        "updatedAt" to entry.updatedAt
    )

    private fun sessionData(session: MeditationSession) = mapOf(
        "id" to session.id,
        "meditationId" to session.meditationId,
        "title" to session.title,
        "seconds" to session.seconds,
        "completedAt" to session.completedAt
    )

    // --- Sync now ---
    // Makes Room and Firestore match. Throws an exception (with a message to show) if it fails.
    // 1. Download the user's cloud copies and add any that are missing here
    //    (for journal entries, keep whichever copy has the newer updatedAt).
    // 2. Upload every local row, so the cloud has everything this phone has.
    // We download first so that an older copy on this phone can't overwrite a newer one in the cloud.
    suspend fun syncNow(database: AppDatabase) {
        if (!isConfigured()) throw IllegalStateException("Cloud backup is not configured")
        signIn()
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: throw IllegalStateException(status)
        val userDocument = FirebaseFirestore.getInstance().collection("users").document(uid)
        val moodDao = database.moodDao()
        val journalDao = database.journalDao()
        val sessionDao = database.meditationSessionDao()

        // Give up after 30 seconds (e.g. no internet) instead of showing "Syncing�" for ever.
        withTimeout(30_000) {
            // 1a. Moods never change, so a downloaded mood is simply inserted (REPLACE).
            for (document in userDocument.collection("moods").get().await()) {
                moodDao.insert(
                    MoodLog(
                        id = document.id,
                        mood = document.getString("mood") ?: "",
                        createdAt = document.getLong("createdAt") ?: 0
                    )
                )
            }

            // 1b. Journal entries can be edited, so only keep the cloud copy if it is newer.
            for (document in userDocument.collection("journal").get().await()) {
                val cloudEntry = JournalEntry(
                    id = document.id,
                    title = document.getString("title") ?: "",
                    body = document.getString("body") ?: "",
                    createdAt = document.getLong("createdAt") ?: 0,
                    updatedAt = document.getLong("updatedAt") ?: 0
                )
                val localEntry = journalDao.getById(cloudEntry.id)
                if (localEntry == null || cloudEntry.updatedAt > localEntry.updatedAt) {
                    journalDao.save(cloudEntry)
                }
            }

            // 1c. Sessions never change either, so they are inserted (REPLACE).
            for (document in userDocument.collection("sessions").get().await()) {
                sessionDao.insert(
                    MeditationSession(
                        id = document.id,
                        meditationId = document.getString("meditationId") ?: "",
                        title = document.getString("title") ?: "",
                        seconds = (document.getLong("seconds") ?: 0).toInt(),
                        completedAt = document.getLong("completedAt") ?: 0
                    )
                )
            }

            // 2. Upload every local row. await() waits for each write, so errors are reported.
            for (mood in moodDao.allMoods().first()) {
                userDocument.collection("moods").document(mood.id).set(moodData(mood)).await()
            }
            for (entry in journalDao.allEntries().first()) {
                userDocument.collection("journal").document(entry.id).set(journalData(entry)).await()
            }
            for (session in sessionDao.allSessions().first()) {
                userDocument.collection("sessions").document(session.id).set(sessionData(session)).await()
            }
        }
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
