package ie.tus.mindspace.data

// Fixed content shown in the app. It is hard-coded here because it rarely changes.

// Short positive sentences. The Home screen shows one each day.
val affirmations = listOf(
    "I am doing my best, and that is enough.",
    "I can take things one step at a time.",
    "I deserve rest as much as I deserve success.",
    "My feelings are valid, and they will pass.",
    "I can pause, breathe and begin again."
)

// The two kinds of meditation: Guided (with instructions) or Timed (just a quiet timer).
enum class MeditationType { Guided, Timed }

// One meditation the student can start from the Meditate tab.
data class Meditation(
    val id: String,
    val title: String,
    val description: String,
    val minutes: Int,
    val type: MeditationType
)

// The fixed list of meditations shown on the Meditate tab.
val meditations = listOf(
    Meditation("calming-breath", "Calming Breath", "Slow breathing to settle a busy or anxious mind.", 5, MeditationType.Guided),
    Meditation("body-scan", "Body Scan", "Gently notice each part of your body, from head to toe.", 10, MeditationType.Guided),
    Meditation("gratitude", "Gratitude Moment", "Think of three good things from today.", 3, MeditationType.Guided),
    Meditation("quiet-5", "Quiet Five", "Five minutes of silence. Just sit and breathe.", 5, MeditationType.Timed),
    Meditation("quiet-15", "Quiet Fifteen", "A longer silent sit for when you have time.", 15, MeditationType.Timed)
)

// TUS Student Support contact details, used by the Contact Us screen.
// TODO: replace these placeholders with the real details from TUS Student Support.
object SupportContacts {
    const val PHONE = "TODO: Student Support phone"
    const val HOURS = "TODO: Student Support opening hours"
    const val EMAIL = "TODO: Student Support email"
    const val EMERGENCY = "112" // Irish/EU emergency number
}
