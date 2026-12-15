package ie.tus.mindspace.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

// The database queries for moods. Room writes the code for these functions for us.
@Dao
interface MoodDao {
    // Saves one mood. "suspend" means it runs in the background without freezing the screen.
    // REPLACE: if a mood with the same id already exists (e.g. downloaded by "Sync now"), overwrite it.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(moodLog: MoodLog)

    // Every mood, used by "Sync now" to upload them all.
    @Query("SELECT * FROM mood_logs")
    fun allMoods(): Flow<List<MoodLog>>

    // The newest mood saved since startOfDay (midnight today), or null if none.
    // It is a Flow, so the screen is told again every time the table changes.
    @Query("SELECT * FROM mood_logs WHERE createdAt >= :startOfDay ORDER BY createdAt DESC LIMIT 1")
    fun latestMoodSince(startOfDay: Long): Flow<MoodLog?>
}

// The database queries for journal entries.
@Dao
interface JournalDao {
    // "Upsert" = insert the entry if its id is new, or update the existing row if not.
    // So one function handles both a new entry and an edited one.
    @Upsert
    suspend fun save(entry: JournalEntry)

    // Removes the entry with the same id.
    @Delete
    suspend fun delete(entry: JournalEntry)

    // One entry by its id, or null if it doesn't exist. Used to open an entry for editing.
    @Query("SELECT * FROM journal_entries WHERE id = :id")
    suspend fun getById(id: String): JournalEntry?

    // Every entry, newest first. A Flow, so the list updates by itself after a save or delete.
    @Query("SELECT * FROM journal_entries ORDER BY createdAt DESC")
    fun allEntries(): Flow<List<JournalEntry>>
}

// The database queries for finished meditation sessions.
@Dao
interface MeditationSessionDao {
    // Saves one finished session. REPLACE: overwrite a session with the same id (e.g. from "Sync now").
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: MeditationSession)

    // Every session, newest first. Used for the streak and the minutes this week.
    @Query("SELECT * FROM meditation_sessions ORDER BY completedAt DESC")
    fun allSessions(): Flow<List<MeditationSession>>
}

// The database queries for the single settings row.
@Dao
interface SettingsDao {
    // Saves the settings (insert the first time, update after that).
    @Upsert
    suspend fun save(settings: AppSettings)

    // The settings row, or null if nothing has been saved yet.
    @Query("SELECT * FROM settings WHERE id = 'settings'")
    fun settings(): Flow<AppSettings?>
}
