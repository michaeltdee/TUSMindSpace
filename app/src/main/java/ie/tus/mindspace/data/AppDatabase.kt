package ie.tus.mindspace.data

import androidx.room.Database
import androidx.room.RoomDatabase

// The app's Room database. It lists the tables (entities) and gives access to each DAO.
// Room generates the real implementation of this class at build time (using KSP).
@Database(entities = [MoodLog::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun moodDao(): MoodDao
}
