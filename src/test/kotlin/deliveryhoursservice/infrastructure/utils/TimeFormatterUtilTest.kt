package deliveryhoursservice.infrastructure.utils

import deliveryhoursservice.infrastructure.utils.TimeFormatterUtil
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.LocalTime

class TimeFormatterUtilTest {
    @Test
    fun `formatTimeRange should format whole hours without minutes`() {
        val start = LocalTime.of(9, 0)
        val end = LocalTime.of(17, 0)
        val expected = "09-17"

        val result = TimeFormatterUtil.formatTimeRange(start, end)

        assertEquals(expected, result)
    }

    @Test
    fun `formatTimeRange should format times with minutes`() {
        val start = LocalTime.of(9, 15)
        val end = LocalTime.of(17, 45)
        val expected = "09:15-17:45"

        val result = TimeFormatterUtil.formatTimeRange(start, end)

        assertEquals(expected, result)
    }

    @Test
    fun `formatTimeRange should mix hour-only and minute formats`() {
        val start = LocalTime.of(9, 0)
        val end = LocalTime.of(17, 30)
        val expected = "09-17:30"

        val result = TimeFormatterUtil.formatTimeRange(start, end)

        assertEquals(expected, result)
    }
}
