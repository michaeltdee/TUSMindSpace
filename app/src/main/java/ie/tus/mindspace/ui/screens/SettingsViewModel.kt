package ie.tus.mindspace.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import ie.tus.mindspace.notifications.showReminder
import kotlinx.coroutines.launch

// Holds the Settings screen's actions.
class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    // Shows the reminder notification straight away, so it can be tested.
    fun sendTestReminder() {
        viewModelScope.launch {
            showReminder(getApplication())
        }
    }
}
