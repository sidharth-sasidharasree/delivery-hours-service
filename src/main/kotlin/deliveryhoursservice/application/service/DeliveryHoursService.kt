package deliveryhoursservice.application.service

import deliveryhoursservice.infrastructure.config.MIN_DURATION_STRATEGY_INTERVAL
import deliveryhoursservice.domain.interfaces.HoursProvider
import deliveryhoursservice.domain.models.DeliveryHoursResponse
import deliveryhoursservice.domain.services.TimeSlotIntersectionService
import deliveryhoursservice.domain.strategy.MinDurationStrategy
import deliveryhoursservice.domain.exception.ApiException
import io.ktor.server.plugins.BadRequestException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import java.util.logging.Logger

/**
 * Service responsible for fetching and calculating delivery hours
 * by intersecting venue and courier time slots.
 *
 * @property venueServiceProvider Provides opening hours for venues.
 * @property courierServiceProvider Provides delivery hours for couriers.
 * @property timeSlotIntersectionService Service to calculate intersection of time slots.
 */
class DeliveryHoursService(
    private val venueServiceProvider: HoursProvider,
    private val courierServiceProvider: HoursProvider,
    private val timeSlotIntersectionService: TimeSlotIntersectionService,
) {
    private val logger = Logger.getLogger(DeliveryHoursService::class.java.name)

    suspend fun getDeliveryHours(
        citySlug: String?,
        venueId: String?,
    ): DeliveryHoursResponse {
        try {
            logger.info("Validating inputs citySlug=$citySlug, venueId=$venueId")
            validateInputs(citySlug, venueId)

            val (venueHours, courierHours) =
                coroutineScope {
                    val venueHoursDeferred = async { venueServiceProvider.getHours(venueId!!) }
                    val courierHoursDeferred = async { courierServiceProvider.getHours(citySlug!!) }
                    Pair(venueHoursDeferred.await(), courierHoursDeferred.await())
                }
            logger.info("Fetched venueHours and courierHours successfully")
            val strategy = getStrategy()
            val result = timeSlotIntersectionService.getIntersection(venueHours, courierHours, strategy)

            logger.info("Calculated delivery hours intersection successfully")
            return result
        } catch (ex: BadRequestException) {
            logger.warning("BadRequestException: ${ex.message}")
            throw ex
        } catch (ex: Exception) {
            logger.severe("Failed to fetch delivery hours: ${ex.message}")
            throw ApiException("Unable to fetch delivery hours: ${ex.message}")
        }
    }

    private fun getStrategy() = MinDurationStrategy(MIN_DURATION_STRATEGY_INTERVAL as Int)

    private fun validateInputs(
        citySlug: String?,
        venueId: String?,
    ) {
        if (venueId.isNullOrBlank()) throw BadRequestException("venueId must not be null or blank")
        if (citySlug.isNullOrBlank()) throw BadRequestException("citySlug must not be null or blank")
    }
}
