package deliveryhoursservice.infrastructure.utils

import java.time.LocalTime

/**
 * Utility object for formatting and converting time values.
 *
 * Provides helper functions to format time ranges into strings and convert seconds into LocalTime instances.
 */
object TimeFormatterUtil {
    fun formatTimeRange(
        start: LocalTime,
        end: LocalTime,
    ): String {
        return "${secondsToFormattedTime(start)}-${secondsToFormattedTime(end)}"
    }

    fun toLocalTimeFromSeconds(seconds: Int): LocalTime {
        val normalizedSeconds = seconds % 86400
        return LocalTime.ofSecondOfDay(normalizedSeconds.toLong())
    }

    private fun secondsToFormattedTime(time: LocalTime): String {
        val hours = time.hour
        val minutes = time.minute
        return if (minutes == 0) {
            "%02d".format(hours)
        } else {
            "%02d:%02d".format(hours, minutes)
        }
    }
}
