package ie.tus.mindspace

import android.app.Application
import androidx.room.Room
import ie.tus.mindspace.data.AppDatabase

// Android creates this class once, before any screen, when the app process starts
// (it is named in AndroidManifest.xml). We build the database here so the whole app shares one copy.
class MindSpaceApplication : Application() {
    lateinit var database: AppDatabase

    override fun onCreate() {
        super.onCreate()
        database = Room.databaseBuilder(this, AppDatabase::class.java, "mindspace.db")
            // While developing: if the version number changes, delete the old tables and start
            // empty instead of writing a migration. (This loses saved data, which is fine for now.)
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }
}
