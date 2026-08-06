package com.motosos.driver.core.security.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RateLimiterTest {

    private var now = 0L
    private val limiter = RateLimiter(clock = { now })

    @Test
    fun `allows up to max permits within window`() {
        assertTrue(limiter.allow("trips", maxPermits = 3, windowMillis = 1_000))
        assertTrue(limiter.allow("trips", maxPermits = 3, windowMillis = 1_000))
        assertTrue(limiter.allow("trips", maxPermits = 3, windowMillis = 1_000))
        assertFalse(limiter.allow("trips", maxPermits = 3, windowMillis = 1_000))
    }

    @Test
    fun `window resets after elapsed time`() {
        assertTrue(limiter.allow("otp", maxPermits = 1, windowMillis = 1_000))
        assertFalse(limiter.allow("otp", maxPermits = 1, windowMillis = 1_000))
        now = 1_001
        assertTrue(limiter.allow("otp", maxPermits = 1, windowMillis = 1_000))
    }

    @Test
    fun `keys are isolated`() {
        assertTrue(limiter.allow("a", maxPermits = 1, windowMillis = 1_000))
        assertFalse(limiter.allow("a", maxPermits = 1, windowMillis = 1_000))
        assertTrue(limiter.allow("b", maxPermits = 1, windowMillis = 1_000))
    }

    @Test
    fun `zero permits always denies`() {
        assertFalse(limiter.allow("x", maxPermits = 0, windowMillis = 1_000))
    }
}
