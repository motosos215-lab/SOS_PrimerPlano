package com.motosos.driver.core.security.util

import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RateLimiter @Inject constructor(
    private val clock: () -> Long = System::currentTimeMillis,
) {

    private val windows = ConcurrentHashMap<String, Window>()

    fun allow(key: String, maxPermits: Int, windowMillis: Long): Boolean {
        if (maxPermits <= 0) return false
        val now = clock()
        var allowed = false
        windows.compute(key) { _, existing ->
            val current = when {
                existing == null || now - existing.start >= windowMillis -> Window(now, 0)
                else -> existing
            }
            allowed = current.count < maxPermits
            if (allowed) current.copy(count = current.count + 1) else current
        }
        return allowed
    }

    fun reset(key: String) {
        windows.remove(key)
    }

    private data class Window(
        val start: Long,
        val count: Int,
    )
}
