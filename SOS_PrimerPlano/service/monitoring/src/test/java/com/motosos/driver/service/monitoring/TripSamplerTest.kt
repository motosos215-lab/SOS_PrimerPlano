package com.motosos.driver.service.monitoring

import com.motosos.driver.domain.model.Location
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TripSamplerTest {

    @Test
    fun `first sample produces zero distance and speed`() {
        val sampler = TripSampler(clock = { 0L })

        val result = sampler.onSample(
            location = location(19.4326, -99.1332),
            batteryPercent = 80,
            smartwatchConnected = true,
        )

        assertEquals(0.0, result.stats.distanceMeters, 0.0001)
        assertEquals(0.0, result.stats.speedKmh, 0.0001)
        assertEquals(80, result.stats.batteryPercent)
        assertTrue(result.stats.smartwatchConnected)
        assertFalse(result.detectedAccident)
    }

    @Test
    fun `moving between samples accumulates distance and speed`() {
        var now = 0L
        val sampler = TripSampler(clock = { now })
        sampler.start()

        sampler.onSample(location(19.4326, -99.1332), 80, false)
        now = 10_000L
        val result = sampler.onSample(location(19.4336, -99.1332), 80, false)

        assertEquals(111.0, result.stats.distanceMeters, 5.0)
        assertEquals(39.96, result.stats.speedKmh, 2.0)
        assertEquals(10L, result.stats.durationSeconds)
        assertFalse(result.detectedAccident)
    }

    @Test
    fun `hard deceleration between samples triggers possible accident`() {
        var now = 0L
        val sampler = TripSampler(clock = { now })
        sampler.start()

        now = 0L
        sampler.onSample(location(19.4326, -99.1332), 80, false)
        now = 10_000L
        val fastResult = sampler.onSample(location(19.4426, -99.1332), 80, false)

        now = 10_100L
        val result = sampler.onSample(location(19.44261, -99.1332), 80, false)

        assertTrue(fastResult.stats.speedKmh > 0)
        assertTrue(result.detectedAccident)
    }

    @Test
    fun `risk score is carried into stats`() {
        var now = 0L
        val sampler = TripSampler(clock = { now })
        sampler.start()

        sampler.onSample(location(19.4326, -99.1332), 80, false)
        now = 10_000L
        val result = sampler.onSample(location(19.4426, -99.1332), 80, false)

        assertTrue(result.stats.riskScore > 0)
    }

    private fun location(latitude: Double, longitude: Double) =
        Location(latitude, longitude, accuracyMeters = 5f)
}
