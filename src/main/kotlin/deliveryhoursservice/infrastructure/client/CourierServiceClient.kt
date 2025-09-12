package deliveryhoursservice.infrastructure.client

import deliveryhoursservice.domain.models.TimeSlotResponse
import deliveryhoursservice.infrastructure.utils.CacheUtil
import deliveryhoursservice.infrastructure.utils.RetryUtil.retry
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import java.util.logging.Logger

/**
 * Client responsible for fetching delivery hours from the Courier Service API.
 *
 * @property httpClient The [HttpClient] used for making HTTP requests.
 * @property baseUrl The base URL of the Courier Service API.
 */
class CourierServiceClient(private val httpClient: HttpClient, private val baseUrl: String) {
    private val logger: Logger = Logger.getLogger(CourierServiceClient::class.java.name)

    private val cache = CacheUtil<String, TimeSlotResponse>()

    suspend fun getDeliveryHours(citySlug: String): TimeSlotResponse {
        val url = "$baseUrl/delivery-hours?city=$citySlug"
        logger.info("Fetching delivery hours for citySlug: $citySlug from URL: $url")

        return try {
            val response =
                retry(times = 1, delayMs = 500) {
                    httpClient.get(url).body<TimeSlotResponse>()
                }
            cache.put(citySlug, response)
            response
        } catch (e: Exception) {
            logger.warning("Failed to fetch delivery hours for $citySlug: ${e.message}")
            val cached = cache.get(citySlug)
            if (cached != null) {
                logger.info("Using cached delivery hours for $citySlug")
                cached
            } else {
                logger.severe("No cached response found for $citySlug. Throwing exception.")
                throw RuntimeException(
                    "Delivery hours for city $citySlug not available",
                    e,
                )
            }
        }
    }
}
