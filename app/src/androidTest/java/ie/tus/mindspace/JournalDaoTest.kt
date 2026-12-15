package ie.tus.mindspace

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import ie.tus.mindspace.data.AppDatabase
import ie.tus.mindspace.data.JournalDao
import ie.tus.mindspace.data.JournalEntry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

// Instrumented test for JournalDao. It runs on the emulator (Room needs Android), using a
// database kept only in memory, so it starts empty and never touches the app's real data.
@RunWith(AndroidJUnit4::class)
class JournalDaoTest {
    private lateinit var database: AppDatabase
    private lateinit var journalDao: JournalDao

    // Runs before the test: create a fresh, empty in-memory database.
    @Before
    fun createDatabase() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        journalDao = database.journalDao()
    }

    // Runs after the test: close the database (it is then thrown away).
    @After
    fun closeDatabase() {
        database.close()
    }

    // Insert an entry, read it back, update it, delete it, and check the list is empty.
    // runBlocking lets the test call the DAO's suspend functions and wait for them.
    @Test
    fun insertReadUpdateDelete() = runBlocking {
        val entry = JournalEntry(title = "First day", body = "Feeling good.")

        // Insert, then read it back by id.
        journalDao.save(entry)
        assertEquals(entry, journalDao.getById(entry.id))

        // Update the title (same id), then check the change was saved.
        val updated = entry.copy(title = "First day at TUS")
        journalDao.save(updated)
        assertEquals("First day at TUS", journalDao.getById(entry.id)?.title)

        // Delete it: it can't be found any more and the list is empty.
        journalDao.delete(updated)
        assertNull(journalDao.getById(entry.id))
        assertTrue(journalDao.allEntries().first().isEmpty())
    }
}
