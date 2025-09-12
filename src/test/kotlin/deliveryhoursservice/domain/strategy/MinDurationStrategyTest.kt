package deliveryhoursservice.domain.strategy

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import kotlin.test.Test

class MinDurationStrategyTest {
    private val strategy = MinDurationStrategy(minimumMinutes = 30)

    @Test
    fun `should return false when start is after end`() {
        val start = 65000
        val end = 50000

        val result = strategy.shouldMerge(start, end)

        assertFalse(result)
    }

    @Test
    fun `should return false when duration is less than minimum`() {
        val start = 50000
        val end = 51000

        val result = strategy.shouldMerge(start, end)

        assertFalse(result)
    }

    @Test
    fun `should return true when duration is greater than minimum and start is before end`() {
        val start = 50000
        val end = 88200

        val result = strategy.shouldMerge(start, end)

        assertTrue(result)
    }
}
