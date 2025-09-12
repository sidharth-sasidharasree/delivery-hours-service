package deliveryhoursservice.infrastructure.utils

import kotlinx.coroutines.delay

/**
 * Utility object providing a retry mechanism for suspending functions.
 *
 * Allows executing a suspendable block multiple times with delays in between attempts,
 * useful for handling transient failures such as network errors.
 */
object RetryUtil {
    suspend fun <T> retry(
        times: Int = 3,
        delayMs: Long = 1000,
        block: suspend () -> T,
    ): T {
        var lastException: Exception? = null

        repeat(times) { attempt ->
            try {
                return block()
            } catch (e: Exception) {
                lastException = e
                if (attempt < times - 1) {
                    delay(delayMs)
                }
            }
        }

        throw lastException ?: IllegalStateException("Unknown error in retry block")
    }
}
