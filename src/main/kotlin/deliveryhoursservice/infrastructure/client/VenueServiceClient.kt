package deliveryhoursservice.infrastructure.client

import deliveryhoursservice.domain.models.TimeSlotResponse
import deliveryhoursservice.infrastructure.utils.CacheUtil
import deliveryhoursservice.infrastructure.utils.RetryUtil.retry
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import java.util.logging.Logger

/**
 * Client responsible for fetching opening hours from the Venue Service API.
 *
 * @property httpClient The [HttpClient] used for making HTTP requests.
 * @property baseUrl The base URL of the Courier Service API.
 */
class VenueServiceClient(private val httpClient: HttpClient, private val baseUrl: String) {
    private val logger: Logger = Logger.getLogger(VenueServiceClient::class.java.name)

    private val cache = CacheUtil<String, TimeSlotResponse>()

    suspend fun getOpeningHours(venueId: String): TimeSlotResponse {
        val url = "$baseUrl/venues/$venueId/opening-hours"

        logger.info("Fetching opening hours for venue: $venueId from URL: $url")
        return try {
            val response =
                retry(times = 1, delayMs = 500) {
                    httpClient.get(url).body<TimeSlotResponse>()
                }
            cache.put(venueId, response)
            response
        } catch (e: Exception) {
            logger.warning("Failed to fetch delivery hours for $venueId: ${e.message}")
            val cached = cache.get(venueId)
            if (cached != null) {
                logger.info("Using cached opening hours for $venueId")
                cached
            } else {
                logger.severe("No cached response found for $venueId. Throwing exception.")
                throw RuntimeException(
                    "Opening hours for venue $venueId not available",
                    e,
                )
            }
        }
    }
}
