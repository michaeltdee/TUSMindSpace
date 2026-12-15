package ie.tus.mindspace.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

// The name of our one daily reminder job, so it can be replaced or cancelled later.
private const val DAILY_REMINDER_WORK = "daily_reminder"

// The background job that WorkManager runs once a day: it just shows the reminder notification.
// WorkManager runs it even if the app is closed, and keeps the schedule after the phone restarts.
class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        showReminder(applicationContext)
        return Result.success()
    }
}

// Schedules the reminder every 24 hours, starting at the next hour:minute (today or tomorrow).
// enqueueUniquePeriodicWork with a fixed name means there is only ever one reminder job:
// scheduling again (e.g. after changing the time) replaces the old one.
fun scheduleDailyReminder(context: Context, hour: Int, minute: Int) {
    val now = LocalDateTime.now()
    var nextReminder = now.toLocalDate().atTime(hour, minute)
    if (!nextReminder.isAfter(now)) {
        nextReminder = nextReminder.plusDays(1) // that time has already passed today
    }
    val delayMillis = Duration.between(now, nextReminder).toMillis()

    val request = PeriodicWorkRequestBuilder<ReminderWorker>(24, TimeUnit.HOURS)
        .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
        .build()
    WorkManager.getInstance(context)
        .enqueueUniquePeriodicWork(DAILY_REMINDER_WORK, ExistingPeriodicWorkPolicy.REPLACE, request)
}

// Cancels the daily reminder (when the switch is turned off).
fun cancelDailyReminder(context: Context) {
    WorkManager.getInstance(context).cancelUniqueWork(DAILY_REMINDER_WORK)
}
