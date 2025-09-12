package deliveryhoursservice.domain.services

import deliveryhoursservice.domain.strategy.TimeSlotIntersectionStrategy
import deliveryhoursservice.infrastructure.utils.TimeFormatterUtil
import java.util.logging.Logger

class TimeSlotMergerService(
    private val strategy: TimeSlotIntersectionStrategy,
) {
    private val logger = Logger.getLogger(TimeSlotMergerService::class.java.name)

    /**
     * Merges two lists of time slot pairs (in seconds) representing venue and courier availability.
     *
     * @param vSlots List of (start, end) pairs for venue slots (in seconds), or null.
     * @param cSlots List of (start, end) pairs for courier slots (in seconds), or null.
     * @return A formatted string representing the merged time intervals, or null if no intersection.
     *
     */

    fun mergeSlots(
        vSlots: List<Pair<Int, Int>>?,
        cSlots: List<Pair<Int, Int>>?,
    ): String? {
        if (vSlots == null || cSlots == null) {
            logger.warning("One or both slot lists are null. VenueSlots: $vSlots, CourierSlots: $cSlots")
            return null
        }

        val merged = mutableListOf<String>()

        for ((vStart, vEnd) in vSlots) {
            for ((cStart, cEnd) in cSlots) {
                // Check if intervals overlap (including overnight)
                if (vStart < cEnd && cStart < vEnd) {
                    val overlapStart = maxOf(vStart, cStart)
                    val overlapEnd = minOf(vEnd, cEnd)
                    val startTime = getLocalTimeFromSeconds(overlapStart)
                    val endTime = getLocalTimeFromSeconds(overlapEnd)

                    if (strategy.shouldMerge(overlapStart, overlapEnd)) {
                        val formattedRange = TimeFormatterUtil.formatTimeRange(startTime, endTime)
                        merged.add(formattedRange)
                        logger.fine("Added merged time slot: $formattedRange")
                    } else {
                        logger.fine("Overlap duration does not satisfy merge strategy: ($startTime, $endTime)")
                    }
                }
            }
        }

        val result = if (merged.isNotEmpty()) merged.joinToString(", ") else null
        logger.info("Merge result: $result")

        return result
    }

    private fun getLocalTimeFromSeconds(overlapStart: Int) = TimeFormatterUtil.toLocalTimeFromSeconds(overlapStart)
}
