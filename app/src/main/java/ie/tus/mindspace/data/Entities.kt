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
