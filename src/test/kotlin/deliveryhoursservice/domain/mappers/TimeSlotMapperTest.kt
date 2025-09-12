package deliveryhoursservice.domain.mappers

import deliveryhoursservice.domain.models.TimeSlot
import deliveryhoursservice.domain.models.TimeSlotResponse
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class TimeSlotMapperTest {
    @Test
    fun `should flatten single open-close pair`() {
        val input: TimeSlotResponse =
            mapOf(
                "Monday" to listOf(TimeSlot(open = 3600), TimeSlot(close = 7200)),
            )

        val result = TimeSlotMapper.flattenTimeSlotResponse(input)

        assertEquals(listOf(Pair(3600, 7200)), result["Monday"])
    }

    @Test
    fun `should flatten multiple open-close pairs on same day`() {
        val input: TimeSlotResponse =
            mapOf(
                "Tuesday" to
                    listOf(
                        TimeSlot(open = 3600), TimeSlot(close = 7200),
                        TimeSlot(open = 14400), TimeSlot(close = 18000),
                    ),
            )

        val result = TimeSlotMapper.flattenTimeSlotResponse(input)

        assertEquals(
            listOf(Pair(3600, 7200), Pair(14400, 18000)),
            result["Tuesday"],
        )
    }

    @Test
    fun `should skip unmatched close time`() {
        val input: TimeSlotResponse =
            mapOf(
                "Wednesday" to listOf(TimeSlot(close = 7200)),
            )

        val result = TimeSlotMapper.flattenTimeSlotResponse(input)

        assertNull(result["Wednesday"])
    }

    @Test
    fun `should warn and ignore unmatched open time`() {
        val input: TimeSlotResponse =
            mapOf(
                "Thursday" to listOf(TimeSlot(open = 3600)),
            )

        val result = TimeSlotMapper.flattenTimeSlotResponse(input)

        assertNull(result["Thursday"])
    }

    @Test
    fun `should return empty map when response is empty`() {
        val input: TimeSlotResponse = emptyMap()

        val result = TimeSlotMapper.flattenTimeSlotResponse(input)

        assertTrue(result.isEmpty())
    }

    @Test
    fun `should merge cross-day interval into open day`() {
        val response: TimeSlotResponse =
            mapOf(
                "Monday" to listOf(TimeSlot(open = 72000)),
                "Tuesday" to listOf(TimeSlot(close = 3600)),
            )
        val result = TimeSlotMapper.flattenTimeSlotResponse(response)

        val expected =
            mapOf(
                "Monday" to listOf(Pair(72000, 3600 + 86400)),
            )

        assertEquals(expected, result)
    }
}
