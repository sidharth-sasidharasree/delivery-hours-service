package deliveryhoursservice.infrastructure.adapter

import deliveryhoursservice.domain.models.TimeSlot
import deliveryhoursservice.domain.models.TimeSlotResponse
import deliveryhoursservice.infrastructure.client.CourierServiceClient
import kotlinx.coroutines.test.runTest
import org.mockito.Mockito.mock
import org.mockito.kotlin.whenever
import kotlin.test.Test
import kotlin.test.assertEquals

class CourierServiceAdapterTest {
    private val courierServiceClient: CourierServiceClient = mock()
    private val adapter = CourierServiceAdapter(courierServiceClient)

    @Test
    fun `should return delivery hours from courier service client`() =
        runTest {
            // given
            val citySlug = "helsinki"
            val expectedResponse: TimeSlotResponse =
                mapOf(
                    "monday" to
                        listOf(
                            TimeSlot(open = 14 * 3600),
                            TimeSlot(close = 20 * 3600),
                        ),
                )
            whenever(courierServiceClient.getDeliveryHours(citySlug)).thenReturn(expectedResponse)

            val result = adapter.getHours(citySlug)

            assertEquals(expectedResponse, result)
        }
}
