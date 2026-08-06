package com.motosos.driver.service.monitoring

import com.motosos.driver.domain.model.Location
import com.motosos.driver.domain.model.TripStats
import com.motosos.driver.domain.trip.AccidentDetector
import com.motosos.driver.domain.trip.GeoMath
import com.motosos.driver.domain.trip.RiskScoreCalculator

data class TripSampleResult(
    val stats: TripStats,
    val detectedAccident: Boolean,
)

class TripSampler(
    private val clock: () -> Long = { System.currentTimeMillis() },
    private val riskCalculator: RiskScoreCalculator = RiskScoreCalculator(),
    private val accidentDetector: AccidentDetector = AccidentDetector(),
) {
    private var startedAt: Long = 0L
    private var lastLocation: Location? = null
    private var lastSampleAt: Long = 0L
    private var lastSpeedKmh: Double = 0.0
    private var totalDistanceMeters: Double = 0.0
    private var started: Boolean = false

    fun start() {
        startedAt = clock()
        lastLocation = null
        lastSampleAt = 0L
        lastSpeedKmh = 0.0
        totalDistanceMeters = 0.0
        started = true
    }

    fun onSample(
        location: Location,
        batteryPercent: Int,
        smartwatchConnected: Boolean,
    ): TripSampleResult {
        val now = clock()
        if (!started) start()
        var detectedAccident = false
        var speedKmh = 0.0
        lastLocation?.let { previous ->
            val deltaSeconds = (now - lastSampleAt).toDouble() / 1000.0
            val segmentMeters = GeoMath.distanceMeters(previous, location)
            totalDistanceMeters += segmentMeters
            if (deltaSeconds > 0.0) {
                speedKmh = segmentMeters / deltaSeconds * 3.6
                detectedAccident = accidentDetector.isHardDeceleration(
                    previousSpeedKmh = lastSpeedKmh,
                    currentSpeedKmh = speedKmh,
                    elapsedSeconds = deltaSeconds,
                )
            }
        }
        lastSpeedKmh = speedKmh
        lastLocation = location
        lastSampleAt = now
        val stats = TripStats(
            durationSeconds = (now - startedAt) / 1000L,
            speedKmh = speedKmh,
            distanceMeters = totalDistanceMeters,
            gpsAccuracyMeters = location.accuracyMeters,
            batteryPercent = batteryPercent,
            smartwatchConnected = smartwatchConnected,
            riskScore = riskCalculator.compute(speedKmh, location.accuracyMeters),
        )
        return TripSampleResult(stats = stats, detectedAccident = detectedAccident)
    }
}
