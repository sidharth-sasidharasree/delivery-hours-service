package deliveryhoursservice.domain.services

import deliveryhoursservice.domain.models.TimeSlot
import deliveryhoursservice.domain.models.TimeSlotResponse
import deliveryhoursservice.domain.strategy.MinDurationStrategy
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import java.time.DayOfWeek

class TimeSlotIntersectionServiceTest {
    private val mockStrategy = mock<MinDurationStrategy>()
    private val service = TimeSlotIntersectionService()

    @Test
    fun `should return Closed for all days when merger returns null`() {
        val venue = fakeTimeSlotVenueResponse()
        val courier = fakeTimeSlotCourierResponse()

        whenever(mockStrategy.shouldMerge(any(), any())).thenReturn(false)

        val result = service.getIntersection(venue, courier, mockStrategy)

        assertEquals(7, result.deliveryHours.size)
        result.deliveryHours.values.forEach { assertEquals("Closed", it) }
    }

    @Test
    fun `should return intersection result for each day`() {
        val venue = fakeTimeSlotVenueResponse()
        val courier = fakeTimeSlotCourierResponse()
        val expected = "04:26-14"

        whenever(mockStrategy.shouldMerge(any(), any())).thenReturn(true)

        val result = service.getIntersection(venue, courier, mockStrategy)

        assertEquals(7, result.deliveryHours.size)
        result.deliveryHours.values.forEach { assertEquals(expected, it) }
    }

    @Test
    fun `should throw RuntimeException when strategy throws internally`() {
        val venue = fakeTimeSlotVenueResponse()
        val courier = fakeTimeSlotCourierResponse()

        whenever(mockStrategy.shouldMerge(any(), any())).thenThrow(RuntimeException("Boom"))

        val ex =
            assertThrows(RuntimeException::class.java) {
                service.getIntersection(venue, courier, mockStrategy)
            }

        assertTrue(ex.message!!.contains("Unable to calculate intersection"))
    }

    private fun fakeTimeSlotCourierResponse(): TimeSlotResponse {
        return DayOfWeek.entries.associate {
                day ->
            day.name.lowercase() to listOf(TimeSlot(open = 16000), TimeSlot(close = 50400))
        }
    }

    private fun fakeTimeSlotVenueResponse(): TimeSlotResponse {
        return DayOfWeek.entries.associate {
                day ->
            day.name.lowercase() to listOf(TimeSlot(open = 3000), TimeSlot(close = 80400))
        }
    }
}
