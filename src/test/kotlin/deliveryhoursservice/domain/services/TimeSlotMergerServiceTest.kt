package deliveryhoursservice.domain.services

import deliveryhoursservice.infrastructure.config.MIN_DURATION_STRATEGY_INTERVAL
import deliveryhoursservice.domain.strategy.MinDurationStrategy
import deliveryhoursservice.domain.strategy.TimeSlotIntersectionStrategy
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.verifyNoInteractions
import org.mockito.kotlin.whenever

class TimeSlotMergerServiceTest {
    private val mockStrategy = mock<MinDurationStrategy>()
    private val merger = TimeSlotMergerService(mockStrategy)
    private val minDuration = MIN_DURATION_STRATEGY_INTERVAL as Int

    @Test
    fun `should return null when either slot list is null`() {
        val result1 = merger.mergeSlots(null, listOf(0 to 3600))
        val result2 = merger.mergeSlots(listOf(0 to 3600), null)

        assertNull(result1)
        assertNull(result2)
    }

    @Test
    fun `should return null when no intersections found`() {
        val venueSlots = listOf(0 to 1800)
        val courierSlots = listOf(2000 to 3000)

        val result = merger.mergeSlots(venueSlots, courierSlots)

        assertNull(result)
        verifyNoInteractions(mockStrategy)
    }

    @Test
    fun `should return single merged slot when overlap and strategy allows`() {
        val venueSlots = listOf(0 to 4000)
        val courierSlots = listOf(2000 to 5000)

        whenever(mockStrategy.shouldMerge(any(), any())).thenReturn(true)

        val result = merger.mergeSlots(venueSlots, courierSlots)

        assertEquals("00:33-01:06", result) // 2000s = 00:33, 4000s = 01:06
    }

    @Test
    fun `should return multiple merged slots separated by comma`() {
        val venueSlots = listOf(0 to 4000, 10000 to 12000)
        val courierSlots = listOf(2000 to 5000, 11000 to 13000)

        whenever(mockStrategy.shouldMerge(any(), any())).thenReturn(true)

        val result = merger.mergeSlots(venueSlots, courierSlots)

        assertEquals("00:33-01:06, 03:03-03:20", result)
    }

    @Test
    fun `should merge overnight time slots correctly`() {
        // 13:30 (48600) - 15:00 (54000) same day
        // 16:00 (57600) Monday - 01:00 (90000) Tuesday (overnight)
        val venueSlots =
            listOf(
                48600 to 54000,
                57600 to 90000,
            )
        // 09:00 (32400) - 14:00 (50400) same day
        // 17:00 (61200) Monday - 00:30 (88200) Tuesday (overnight)
        val courierSlots =
            listOf(
                32400 to 50400,
                61200 to 88200,
            )

        val realStrategy =
            object : TimeSlotIntersectionStrategy {
                override fun shouldMerge(
                    start: Int,
                    end: Int,
                ): Boolean {
                    return (end - start) >= (minDuration * 60)
                }
            }
        val merger = TimeSlotMergerService(realStrategy)

        val result = merger.mergeSlots(venueSlots, courierSlots)

        assertEquals("13:30-14, 17-00:30", result)
    }
}
