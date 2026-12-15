package ie.tus.mindspace.ui.screens

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import ie.tus.mindspace.MindSpaceApplication
import ie.tus.mindspace.data.AppSettings
import ie.tus.mindspace.notifications.cancelDailyReminder
import ie.tus.mindspace.notifications.scheduleDailyReminder
import ie.tus.mindspace.notifications.showReminder
import ie.tus.mindspace.sync.CloudSync
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeFormatter

// Holds the Settings screen's data (the saved settings row) and its actions.
class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val database = (application as MindSpaceApplication).database
    private val settingsDao = database.settingsDao()

    // The result of the last "Sync now": "Syncing…", "Last synced at 14:32" or an error ("" before the first sync).
    var syncMessage by mutableStateOf("")
        private set

    // The saved settings, or null if they have never been saved (then the defaults are used).
    val settings: StateFlow<AppSettings?> = settingsDao.settings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Shows the reminder notification straight away, so it can be tested.
    fun sendTestReminder() {
        viewModelScope.launch {
            showReminder(getApplication())
        }
    }

    // "Sync now" button: uploads and downloads everything, then shows when it finished or the error.
    fun syncNow() {
        syncMessage = "Syncing…"
        viewModelScope.launch {
            syncMessage = try {
                CloudSync.syncNow(database)
                "Last synced at " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
            } catch (e: Exception) {
                "Sync failed: ${e.message}"
            }
        }
    }

    // The "Daily reminder" switch was turned on or off.
    fun setReminderEnabled(enabled: Boolean) {
        val current = settings.value ?: AppSettings()
        saveAndSchedule(current.copy(reminderEnabled = enabled))
    }

    // A new time was picked in the time picker.
    fun setReminderTime(hour: Int, minute: Int) {
        val current = settings.value ?: AppSettings()
        saveAndSchedule(current.copy(reminderHour = hour, reminderMinute = minute))
    }

    // Saves the settings to Room, then schedules the daily reminder (if on) or cancels it (if off).
    private fun saveAndSchedule(newSettings: AppSettings) {
        viewModelScope.launch {
            settingsDao.save(newSettings)
        }
        if (newSettings.reminderEnabled) {
            scheduleDailyReminder(getApplication(), newSettings.reminderHour, newSettings.reminderMinute)
        } else {
            cancelDailyReminder(getApplication())
        }
    }
}
