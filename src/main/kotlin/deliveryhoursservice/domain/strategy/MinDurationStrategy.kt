package deliveryhoursservice.domain.strategy

/**
 * Strategy implementation to determine whether a time slot should be included
 * based on a minimum duration condition.
 *
 * @property minimumMinutes the minimum required overlap duration in minutes (default is 30 minutes)
 */
class MinDurationStrategy(private val minimumMinutes: Int = 30) : TimeSlotIntersectionStrategy {
    override fun shouldMerge(
        startInSec: Int,
        endInSec: Int,
    ): Boolean {
        val duration = endInSec - startInSec
        return duration >= minimumMinutes * 60
    }
}
