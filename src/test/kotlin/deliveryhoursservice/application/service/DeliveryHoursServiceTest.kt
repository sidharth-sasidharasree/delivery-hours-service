package deliveryhoursservice.application.service

import deliveryhoursservice.domain.models.TimeSlot
import deliveryhoursservice.domain.services.TimeSlotIntersectionService
import deliveryhoursservice.domain.exception.ApiException
import deliveryhoursservice.infrastructure.adapter.CourierServiceAdapter
import deliveryhoursservice.infrastructure.adapter.VenueServiceAdapter
import io.ktor.server.plugins.BadRequestException
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class DeliveryHoursServiceTest {
    private val venueServiceProvider = mock<VenueServiceAdapter>()
    private val courierServiceProvider = mock<CourierServiceAdapter>()
    private val timeSlotIntersectionService = mock<TimeSlotIntersectionService>()

    private val service =
        DeliveryHoursService(
            venueServiceProvider,
            courierServiceProvider,
            timeSlotIntersectionService,
        )

    @Test
    fun `should throw BadRequestException when venueId is null or blank`() =
        runTest {
            val exception1 =
                assertThrows<BadRequestException> {
                    runBlocking { service.getDeliveryHours("city1", null) }
                }
            assertEquals("venueId must not be null or blank", exception1.message)

            val exception2 =
                assertThrows<BadRequestException> {
                    runBlocking { service.getDeliveryHours("city1", "") }
                }
            assertEquals("venueId must not be null or blank", exception2.message)
        }

    @Test
    fun `should throw BadRequestException when citySlug is null or blank`() =
        runTest {
            val exception1 =
                assertThrows<BadRequestException> {
                    runBlocking { service.getDeliveryHours(null, "venue1") }
                }
            assertEquals("citySlug must not be null or blank", exception1.message)

            val exception2 =
                assertThrows<BadRequestException> {
                    runBlocking { service.getDeliveryHours("", "venue1") }
                }
            assertEquals("citySlug must not be null or blank", exception2.message)
        }

    @Test
    fun `should throw ApiException when any exception occurs`() =
        runTest {
            whenever(venueServiceProvider.getHours(any())).thenThrow(RuntimeException("venue error"))

            val ex =
                assertThrows<ApiException> {
                    runBlocking {
                        service.getDeliveryHours("city1", "venue1")
                    }
                }
            assertTrue(ex.message!!.contains("Unable to fetch delivery hours"))
        }

    @Test
    fun `should return 14-20 when venue is 13-20 and courier is 14-21`() =
        runTest {
            val venueHours = mapOf("monday" to listOf(TimeSlot(open = 13.hoursInSec()), TimeSlot(close = 20.hoursInSec())))
            val courierHours =
                mapOf("monday" to listOf(TimeSlot(open = 14.hoursInSec()), TimeSlot(close = 21.hoursInSec())))

            val result = setupService(venueHours, courierHours).getDeliveryHours("helsinki", "123")
            assertEquals("14-20", result.deliveryHours["Monday"])
        }

    @Test
    fun `should return 13_30-14 and 17-00_30 when venue is 13_30-15, 16-01 and courier is 09-14, 17-00_30`() =
        runTest {
            val venue =
                mapOf(
                    "monday" to
                        listOf(
                            TimeSlot(open = 13.hoursInSec() + 30.minutesInSec()),
                            TimeSlot(close = 15.hoursInSec()),
                            TimeSlot(open = 16.hoursInSec()),
                        ),
                    "tuesday" to
                        listOf(
                            TimeSlot(close = 1.hoursInSec()),
                        ),
                )
            val courier =
                mapOf(
                    "monday" to
                        listOf(
                            TimeSlot(open = 9.hoursInSec()),
                            TimeSlot(close = 14.hoursInSec()),
                            TimeSlot(open = 17.hoursInSec()),
                        ),
                    "tuesday" to
                        listOf(
                            TimeSlot(close = 0.hoursInSec() + 30.minutesInSec()),
                        ),
                )

            val result = setupService(venue, courier).getDeliveryHours("helsinki", "123")
            assertEquals("13:30-14, 17-00:30", result.deliveryHours["Monday"])
        }

    @Test
    fun `should return Closed when venue is 13-15 and courier is 09-13`() =
        runTest {
            val venue =
                mapOf(
                    "monday" to
                        listOf(
                            TimeSlot(open = 13.hoursInSec()),
                            TimeSlot(close = 15.hoursInSec()),
                        ),
                )
            val courier =
                mapOf(
                    "monday" to
                        listOf(
                            TimeSlot(open = 9.hoursInSec()),
                            TimeSlot(close = 13.hoursInSec()),
                        ),
                )

            val result = setupService(venue, courier).getDeliveryHours("helsinki", "123")
            assertEquals("Closed", result.deliveryHours["Monday"])
        }

    @Test
    fun `should return Closed when overlap is less than 30 minutes`() =
        runTest {
            val venue =
                mapOf(
                    "monday" to
                        listOf(
                            TimeSlot(open = 13.hoursInSec()),
                            TimeSlot(close = 15.hoursInSec()),
                        ),
                )
            val courier =
                mapOf(
                    "monday" to
                        listOf(
                            TimeSlot(open = 14.hoursInSec() + 31.minutesInSec()),
                            TimeSlot(close = 16.hoursInSec()),
                        ),
                )

            val result = setupService(venue, courier).getDeliveryHours("helsinki", "123")
            assertEquals("Closed", result.deliveryHours["Monday"])
        }

    @Test
    fun `should return Closed when courier is closed`() =
        runTest {
            val venueHours = mapOf("monday" to listOf(TimeSlot(13.hoursInSec()), TimeSlot(20.hoursInSec())))
            val courierHours = mapOf<String, List<TimeSlot>>("monday" to emptyList())

            val result = setupService(venueHours, courierHours).getDeliveryHours("helsinki", "123")
            assertEquals("Closed", result.deliveryHours["Monday"])
        }

    @Test
    fun `should return Closed when venue is closed`() =
        runTest {
            val venueHours = mapOf<String, List<TimeSlot>>("monday" to emptyList())
            val courierHours = mapOf("monday" to listOf(TimeSlot(10.hoursInSec()), TimeSlot(18.hoursInSec())))

            val result = setupService(venueHours, courierHours).getDeliveryHours("helsinki", "123")
            assertEquals("Closed", result.deliveryHours["Monday"])
        }

    private fun Int.hoursInSec() = this * 3600

    private fun Int.minutesInSec() = this * 60

    private fun setupService(
        venue: Map<String, List<TimeSlot>>,
        courier: Map<String, List<TimeSlot>>,
    ): DeliveryHoursService {
        return DeliveryHoursService(
            venueServiceProvider =
                mock {
                    onBlocking { getHours(any()) } doReturn venue
                },
            courierServiceProvider =
                mock {
                    onBlocking { getHours(any()) } doReturn courier
                },
            timeSlotIntersectionService = TimeSlotIntersectionService(),
        )
    }
}
