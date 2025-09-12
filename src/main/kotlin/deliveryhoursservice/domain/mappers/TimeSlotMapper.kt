package deliveryhoursservice.domain.mappers

import deliveryhoursservice.domain.models.TimeSlotResponse
import java.util.logging.Logger

private const val TWENTY_FOUR_HOURS_IN_SEC = 86400

/**
 * Utility object responsible for transforming raw time slot responses into structured open-close pairs.
 */
object TimeSlotMapper {
    private val logger = Logger.getLogger(TimeSlotMapper::class.java.name)

    fun flattenTimeSlotResponse(response: TimeSlotResponse): Map<String, List<Pair<Int, Int>>> {
        logger.info("Flattening time slot response with days: ${response.keys}")

        val result = mutableMapOf<String, MutableList<Pair<Int, Int>>>()
        var pendingOpen: Pair<String, Int>? = null

        for ((dayName, slots) in response) {
            logger.fine("Processing day: $dayName with slots: $slots")
            for (slot in slots) {
                // If the slot has an open time, store it for pairing later
                if (slot.open != null) {
                    if (pendingOpen != null) {
                        logger.warning("Warning: Unmatched open time on $dayName at $slot.open")
                    }
                    pendingOpen = Pair(dayName, slot.open)

                    // If the slot has a close time, pair it with the previous open
                } else if (slot.close != null) {
                    if (pendingOpen != null) {
                        val (openDay, openTime) = pendingOpen
                        val closeTime =
                            if (openTime < slot.close) {
                                slot.close
                            } else {
                                slot.close + TWENTY_FOUR_HOURS_IN_SEC // add 24 hours in seconds for overnight close
                            }

                        result.getOrPut(openDay) { mutableListOf() }.add(openTime to closeTime)
                        pendingOpen = null
                    } else {
                        // Warn if there's a close time without a corresponding open
                        logger.warning("Warning: Close without open on $dayName at ${slot.close}")
                    }
                }
            }
        }

        // Final check for any unmatched open slot left at the end of the loop
        if (pendingOpen != null) {
            logger.warning("Final unmatched open slot found at end of input: $pendingOpen")
        }

        return result
    }
}
