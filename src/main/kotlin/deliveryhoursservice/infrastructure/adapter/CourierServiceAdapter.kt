package deliveryhoursservice.infrastructure.adapter

import deliveryhoursservice.domain.interfaces.HoursProvider
import deliveryhoursservice.domain.models.TimeSlotResponse
import deliveryhoursservice.infrastructure.client.CourierServiceClient

/**
 * Adapter class to retrieve delivery hours from the Courier Service.
 * Implements the [HoursProvider] interface.
 *
 * @property client The [CourierServiceClient] used to communicate with the courier service API.
 */
class CourierServiceAdapter(
    private val client: CourierServiceClient,
) : HoursProvider {
    override suspend fun getHours(id: String): TimeSlotResponse {
        return client.getDeliveryHours(id)
    }
}
