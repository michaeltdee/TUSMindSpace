package ie.tus.mindspace.data

import androidx.room.Database
import androidx.room.RoomDatabase

// The app's Room database. It lists the tables (entities) and gives access to each DAO.
// Room generates the real implementation of this class at build time (using KSP).
// The version number must go up whenever a table is added or changed.
@Database(entities = [MoodLog::class, JournalEntry::class, MeditationSession::class, AppSettings::class], version = 4)
abstract class AppDatabase : RoomDatabase() {
    abstract fun moodDao(): MoodDao
    abstract fun journalDao(): JournalDao
    abstract fun meditationSessionDao(): MeditationSessionDao
    abstract fun settingsDao(): SettingsDao
}
