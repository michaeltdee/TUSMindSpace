package ie.tus.mindspace.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

// The five moods a student can pick on the Home screen.
enum class Mood { Great, Good, Okay, Low, Anxious }

// One row in the "mood_logs" table: a mood the student picked and when they picked it.
// The mood is stored as its name (e.g. "Good") so the table is easy to read.
@Entity(tableName = "mood_logs")
data class MoodLog(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val mood: String,
    val createdAt: Long = System.currentTimeMillis()
)

// One row in the "journal_entries" table: a journal entry the student wrote.
// updatedAt changes every time the entry is edited and saved.
@Entity(tableName = "journal_entries")
data class JournalEntry(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val body: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

// One row in the "meditation_sessions" table: a finished meditation session.
// seconds is how long the student actually meditated (they may have ended early).
@Entity(tableName = "meditation_sessions")
data class MeditationSession(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val meditationId: String,
    val title: String,
    val seconds: Int,
    val completedAt: Long = System.currentTimeMillis()
)

// The app's settings, stored as a single row with the fixed id "settings"
// (there is only ever one set of settings, so it doesn't need a random id).
@Entity(tableName = "settings")
data class AppSettings(
    @PrimaryKey val id: String = "settings",
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 20,   // default reminder time: 20:00
    val reminderMinute: Int = 0
)
