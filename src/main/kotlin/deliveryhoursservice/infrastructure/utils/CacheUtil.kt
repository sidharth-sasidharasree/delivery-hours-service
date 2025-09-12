package deliveryhoursservice.infrastructure.utils

import com.github.benmanes.caffeine.cache.Caffeine
import java.util.concurrent.TimeUnit

/**
 * A simple generic cache utility backed by Caffeine cache library.
 *
 * @param K The type of keys maintained by this cache.
 * @param V The type of mapped values.
 * @param expireMinutes The time in minutes after which cache entries expire since last write.
 * @param maxSize The maximum number of entries the cache can hold.
 */
class CacheUtil<K, V>(
    expireMinutes: Long = 10,
    maxSize: Long = 500,
) {
    private val cache =
        Caffeine.newBuilder().expireAfterWrite(expireMinutes, TimeUnit.MINUTES).maximumSize(maxSize).build<K, V>()

    fun get(key: K): V? = cache.getIfPresent(key)

    fun put(
        key: K,
        value: V,
    ) = cache.put(key, value)
}
