package com.dudebehinddude.schedulers

import com.dudebehinddude.util.getTimezone
import java.time.Duration
import java.time.LocalDateTime
import java.time.ZonedDateTime
import kotlin.test.Test
import kotlin.test.assertEquals

class BirthdaySchedulerTest {
    private fun eastern(dateTime: String): ZonedDateTime =
        LocalDateTime.parse(dateTime).atZone(getTimezone())

    @Test
    fun `fall back schedules November announcement only once at midnight`() {
        val firstRun = nextBirthdayRun(eastern("2026-10-31T12:00:00"))
        val secondRun = nextBirthdayRun(firstRun)

        assertEquals(eastern("2026-11-01T00:00:05"), firstRun)
        assertEquals(eastern("2026-11-02T00:00:05"), secondRun)
        assertEquals(Duration.ofHours(25), Duration.between(firstRun, secondRun))
    }

    @Test
    fun `spring forward keeps the check at midnight`() {
        val firstRun = eastern("2026-03-08T00:00:05")
        val nextRun = nextBirthdayRun(firstRun)

        assertEquals(eastern("2026-03-09T00:00:05"), nextRun)
        assertEquals(Duration.ofHours(23), Duration.between(firstRun, nextRun))
    }

    @Test
    fun `December announcement is scheduled at the start of December`() {
        assertEquals(
            eastern("2026-12-01T00:00:05"),
            nextBirthdayRun(eastern("2026-11-30T00:00:05"))
        )
    }

    @Test
    fun `startup before midnight grace period checks today`() {
        assertEquals(
            eastern("2026-12-01T00:00:05"),
            nextBirthdayRun(eastern("2026-12-01T00:00:04.999"))
        )
    }

    @Test
    fun `startup after midnight grace period checks tomorrow`() {
        assertEquals(
            eastern("2026-12-02T00:00:05"),
            nextBirthdayRun(eastern("2026-12-01T14:00:00"))
        )
    }
}
