package ie.tus.mindspace.util

import ie.tus.mindspace.data.MeditationSession
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

// Small, pure functions for the "Your progress" numbers. "Pure" means they only use their
// parameters (they don't read the clock or the database), so they are easy to unit test.

// Counts how many days in a row have at least one session, ending today or yesterday.
// (If you haven't meditated yet today, yesterday's streak still counts until the day is over.)
fun streakFrom(dates: List<LocalDate>, today: LocalDate): Int {
    val days = dates.toSet() // a set ignores duplicates: two sessions on one day count once
    var day = if (today in days) today else today.minusDays(1)
    var streak = 0
    // Walk backwards one day at a time while each day has a session.
    while (day in days) {
        streak += 1
        day = day.minusDays(1)
    }
    return streak
}

// Total whole minutes of sessions completed since Monday of this week.
fun minutesThisWeek(sessions: List<MeditationSession>, today: LocalDate): Int {
    val monday = today.with(DayOfWeek.MONDAY)
    val secondsThisWeek = sessions
        .filter { !dateOf(it.completedAt).isBefore(monday) }
        .sumOf { it.seconds }
    return secondsThisWeek / 60
}

// The calendar date (in the phone's time zone) of a time stored as epoch millis.
fun dateOf(millis: Long): LocalDate {
    return Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
}
