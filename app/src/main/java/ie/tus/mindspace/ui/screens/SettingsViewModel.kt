package ie.tus.mindspace.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import ie.tus.mindspace.MindSpaceApplication
import ie.tus.mindspace.data.AppSettings
import ie.tus.mindspace.notifications.cancelDailyReminder
import ie.tus.mindspace.notifications.scheduleDailyReminder
import ie.tus.mindspace.notifications.showReminder
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Holds the Settings screen's data (the saved settings row) and its actions.
class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val settingsDao = (application as MindSpaceApplication).database.settingsDao()

    // The saved settings, or null if they have never been saved (then the defaults are used).
    val settings: StateFlow<AppSettings?> = settingsDao.settings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Shows the reminder notification straight away, so it can be tested.
    fun sendTestReminder() {
        viewModelScope.launch {
            showReminder(getApplication())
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
