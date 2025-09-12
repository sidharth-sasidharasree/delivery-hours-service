package deliveryhoursservice.infrastructure.adapter

import deliveryhoursservice.domain.interfaces.HoursProvider
import deliveryhoursservice.domain.models.TimeSlotResponse
import deliveryhoursservice.infrastructure.client.VenueServiceClient

/**
 * Adapter class to retrieve opening hours from the Venue Service.
 * Implements the [HoursProvider] interface.
 *
 * @property client The [VenueServiceClient] used to communicate with the venue service API.
 */
class VenueServiceAdapter(
    private val client: VenueServiceClient,
) : HoursProvider {
    override suspend fun getHours(id: String): TimeSlotResponse {
        return client.getOpeningHours(id)
    }
}
