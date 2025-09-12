package deliveryhoursservice.infrastructure.adapter

import deliveryhoursservice.domain.models.TimeSlot
import deliveryhoursservice.domain.models.TimeSlotResponse
import deliveryhoursservice.infrastructure.client.VenueServiceClient
import kotlinx.coroutines.test.runTest
import org.mockito.Mockito.mock
import org.mockito.kotlin.whenever
import kotlin.test.Test
import kotlin.test.assertEquals

class VenueServiceAdapterTest {
    private val venueServiceClient: VenueServiceClient = mock()
    private val adapter = VenueServiceAdapter(venueServiceClient)

    @Test
    fun `should return opening hours from venue service client`() =
        runTest {
            // given
            val venueId = "123"
            val expectedResponse: TimeSlotResponse =
                mapOf(
                    "monday" to
                        listOf(
                            TimeSlot(open = 13 * 3600),
                            TimeSlot(close = 20 * 3600),
                        ),
                )
            whenever(venueServiceClient.getOpeningHours(venueId)).thenReturn(expectedResponse)

            val result = adapter.getHours(venueId)

            assertEquals(expectedResponse, result)
        }
}
