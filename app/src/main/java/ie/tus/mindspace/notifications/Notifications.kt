package ie.tus.mindspace.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import ie.tus.mindspace.MainActivity
import ie.tus.mindspace.MindSpaceApplication
import ie.tus.mindspace.R
import ie.tus.mindspace.util.dateOf
import ie.tus.mindspace.util.streakFrom
import kotlinx.coroutines.flow.first
import java.time.LocalDate

// The id of our notification channel, and of the reminder notification itself.
const val REMINDER_CHANNEL_ID = "reminders"
const val REMINDER_NOTIFICATION_ID = 1

// Creates the "Reminders" notification channel. Since Android 8 every notification must belong
// to a channel; the user can turn each channel on or off in the phone's settings.
// Creating a channel that already exists does nothing, so it is safe to call at every start.
fun createNotificationChannel(context: Context) {
    val channel = NotificationChannel(REMINDER_CHANNEL_ID, "Reminders", NotificationManager.IMPORTANCE_DEFAULT)
    channel.description = "Daily reminders to take a mindful moment"
    context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
}

// Shows the "Time for a mindful moment" notification with the current streak.
// It is a suspend function because it reads the sessions from the database to work out the streak.
suspend fun showReminder(context: Context) {
    // On Android 13+ we need the POST_NOTIFICATIONS permission; without it, just do nothing.
    if (Build.VERSION.SDK_INT >= 33 &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
    ) {
        return
    }

    // Current streak: first() takes the sessions list from the Flow once.
    val database = (context.applicationContext as MindSpaceApplication).database
    val sessions = database.meditationSessionDao().allSessions().first()
    val streak = streakFrom(sessions.map { dateOf(it.completedAt) }, LocalDate.now())

    // What happens when the notification is tapped: open MainActivity.
    // A PendingIntent is a "permission slip" that lets the system start our activity later for us.
    val openAppIntent = Intent(context, MainActivity::class.java)
    val pendingIntent = PendingIntent.getActivity(context, 0, openAppIntent, PendingIntent.FLAG_IMMUTABLE)

    val notification = NotificationCompat.Builder(context, REMINDER_CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_notification)
        .setContentTitle("Time for a mindful moment")
        .setContentText("You're on a $streak-day streak. Take a few minutes to breathe.")
        .setContentIntent(pendingIntent)
        .setAutoCancel(true) // remove the notification once it is tapped
        .build()

    NotificationManagerCompat.from(context).notify(REMINDER_NOTIFICATION_ID, notification)
}
