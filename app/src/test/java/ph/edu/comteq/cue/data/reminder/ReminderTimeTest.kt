package ph.edu.comteq.cue.data.reminder

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class ReminderTimeTest {

    private val utc = TimeZone.getTimeZone("UTC")

    private fun millis(
        year: Int,
        month: Int,
        day: Int,
        hour: Int,
        minute: Int
    ): Long = Calendar.getInstance(utc).apply {
        clear()
        set(year, month, day, hour, minute, 0)
    }.timeInMillis

    private fun hourOf(millis: Long): Int =
        Calendar.getInstance(utc).apply { timeInMillis = millis }.get(Calendar.HOUR_OF_DAY)

    @Test
    fun beforeReminderTime_schedulesLaterTheSameDay() {
        val now = millis(2026, Calendar.MARCH, 2, 18, 0)
        val next = ReminderTime.nextTrigger(20, 0, now, utc)
        assertEquals(20, hourOf(next))
        assertEquals(now + 2 * 60 * 60 * 1000L, next)
    }

    @Test
    fun afterReminderTime_schedulesTheNextDay() {
        val now = millis(2026, Calendar.MARCH, 2, 21, 30)
        val next = ReminderTime.nextTrigger(20, 0, now, utc)
        assertEquals(20, hourOf(next))
        assertEquals(now + 22 * 60 * 60 * 1000L + 30 * 60 * 1000L, next)
    }

    @Test
    fun exactlyAtReminderTime_schedulesTheNextDay() {
        val now = millis(2026, Calendar.MARCH, 2, 20, 0)
        val next = ReminderTime.nextTrigger(20, 0, now, utc)
        assertEquals(now + 24 * 60 * 60 * 1000L, next)
    }
}
