package deliveryhoursservice.domain.services

import deliveryhoursservice.domain.mappers.TimeSlotMapper
import deliveryhoursservice.domain.models.DeliveryHoursResponse
import deliveryhoursservice.domain.models.TimeSlotResponse
import deliveryhoursservice.domain.strategy.TimeSlotIntersectionStrategy
import java.time.DayOfWeek
import java.util.logging.Logger

/**
 * Service responsible for calculating the intersection of delivery time slots
 * between venue hours and courier hours using a specified merging strategy.
 */
class TimeSlotIntersectionService() {
    private val logger = Logger.getLogger(TimeSlotIntersectionService::class.java.name)

    fun getIntersection(
        venueHours: TimeSlotResponse,
        courierHours: TimeSlotResponse,
        strategy: TimeSlotIntersectionStrategy,
    ): DeliveryHoursResponse {
        try {
            logger.info("Starting time slot intersection computation")
            logger.fine("Venue hours input: $venueHours")
            logger.fine("Courier hours input: $courierHours")

            val merger = TimeSlotMergerService(strategy)
            val result = mutableMapOf<String, String>()

            val flatVenue = getFlattenedTimeSlotResponse(venueHours)
            val flatCourier = getFlattenedTimeSlotResponse(courierHours)

            for (day in DayOfWeek.entries) {
                val dayKey = day.name.lowercase()
                val dayDisplayKey = dayKey.replaceFirstChar { it.uppercase() }
                val intersection = merger.mergeSlots(flatVenue[dayKey], flatCourier[dayKey])
                result[dayDisplayKey] = intersection ?: "Closed"
            }

            return DeliveryHoursResponse(deliveryHours = result)
        } catch (e: Exception) {
            logger.severe("Unexpected error during time slot intersection: ${e.message}")
            throw RuntimeException("Unable to calculate intersection of time slots: ${e.message}")
        }
    }

    private fun getFlattenedTimeSlotResponse(venueHours: TimeSlotResponse) = TimeSlotMapper.flattenTimeSlotResponse(venueHours)
}
