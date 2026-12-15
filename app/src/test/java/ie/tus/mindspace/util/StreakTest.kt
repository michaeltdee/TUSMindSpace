package ie.tus.mindspace.util

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

// Unit tests for streakFrom. They run on the computer (no emulator needed): ./gradlew test
class StreakTest {
    // A fixed "today" so the tests give the same result whatever day they are run.
    private val today = LocalDate.of(2026, 12, 15)

    @Test
    fun noSessions_streakIsZero() {
        assertEquals(0, streakFrom(emptyList(), today))
    }

    @Test
    fun todayOnly_streakIsOne() {
        assertEquals(1, streakFrom(listOf(today), today))
    }

    @Test
    fun threeDaysInARow_streakIsThree() {
        val dates = listOf(today, today.minusDays(1), today.minusDays(2))
        assertEquals(3, streakFrom(dates, today))
    }

    @Test
    fun gapStopsTheStreak() {
        // Today and yesterday, then a missed day, then two more days: only the last 2 count.
        val dates = listOf(today, today.minusDays(1), today.minusDays(3), today.minusDays(4))
        assertEquals(2, streakFrom(dates, today))
    }
}
