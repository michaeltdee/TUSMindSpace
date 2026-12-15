package ie.tus.mindspace.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// The database queries for moods. Room writes the code for these functions for us.
@Dao
interface MoodDao {
    // Saves one mood. "suspend" means it runs in the background without freezing the screen.
    @Insert
    suspend fun insert(moodLog: MoodLog)

    // The newest mood saved since startOfDay (midnight today), or null if none.
    // It is a Flow, so the screen is told again every time the table changes.
    @Query("SELECT * FROM mood_logs WHERE createdAt >= :startOfDay ORDER BY createdAt DESC LIMIT 1")
    fun latestMoodSince(startOfDay: Long): Flow<MoodLog?>
}
