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

// TODO: replace with real campus coordinates.
// Until then every campus points at the same placeholder spot (roughly the middle of Ireland),
// so the map has somewhere sensible to show.
const val PLACEHOLDER_LATITUDE = 53.4
const val PLACEHOLDER_LONGITUDE = -8.0

// One TUS campus: its name and where to centre the map.
data class Campus(val name: String, val latitude: Double, val longitude: Double)

// The TUS campuses shown as filter chips on the Resources tab.
val campuses = listOf(
    Campus("Moylish", PLACEHOLDER_LATITUDE, PLACEHOLDER_LONGITUDE),
    Campus("Athlone", PLACEHOLDER_LATITUDE, PLACEHOLDER_LONGITUDE),
    Campus("Thurles", PLACEHOLDER_LATITUDE, PLACEHOLDER_LONGITUDE),
    Campus("Clonmel", PLACEHOLDER_LATITUDE, PLACEHOLDER_LONGITUDE),
    Campus("Ennis", PLACEHOLDER_LATITUDE, PLACEHOLDER_LONGITUDE)
)

// A resource is either an ongoing Service or a one-off Event.
enum class ResourceType { Service, Event }

// One wellbeing resource on a campus, with where it is on the map.
data class Resource(
    val id: String,
    val name: String,
    val description: String,
    val type: ResourceType,
    val campus: String,
    val latitude: Double,
    val longitude: Double
)

// Example resources. TODO: replace with the real TUS services/events and their coordinates.
// The coordinates are placeholders, moved a tiny bit apart so the map markers don't sit on top of each other.
val resources = listOf(
    Resource("moylish-counselling", "Student Counselling", "Free, confidential one-to-one support. TODO: real details.", ResourceType.Service, "Moylish", 53.401, -8.001),
    Resource("moylish-yoga", "Lunchtime Yoga", "A gentle weekly yoga class for beginners. TODO: real details.", ResourceType.Event, "Moylish", 53.399, -7.999),
    Resource("athlone-health", "Health Centre", "See a nurse or doctor on campus. TODO: real details.", ResourceType.Service, "Athlone", 53.401, -7.999),
    Resource("athlone-walk", "Mindful Walk", "A slow, guided walk to clear your head. TODO: real details.", ResourceType.Event, "Athlone", 53.399, -8.001),
    Resource("thurles-peer", "Peer Support Drop-in", "Chat to a trained student volunteer. TODO: real details.", ResourceType.Service, "Thurles", 53.400, -8.002),
    Resource("ennis-chaplaincy", "Chaplaincy", "A quiet space and someone to listen. TODO: real details.", ResourceType.Service, "Ennis", 53.400, -7.998)
)
