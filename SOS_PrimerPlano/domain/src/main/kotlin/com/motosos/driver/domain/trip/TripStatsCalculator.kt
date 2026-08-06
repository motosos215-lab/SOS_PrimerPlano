package com.motosos.driver.domain.trip

import com.motosos.driver.domain.model.Location
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

object GeoMath {
    private const val EARTH_RADIUS_METERS = 6_371_000.0

    fun distanceMeters(from: Location, to: Location): Double {
        val deltaLat = Math.toRadians(to.latitude - from.latitude)
        val deltaLng = Math.toRadians(to.longitude - from.longitude)
        val fromLat = Math.toRadians(from.latitude)
        val toLat = Math.toRadians(to.latitude)
        val haversine = sin(deltaLat / 2).pow(2) +
            cos(fromLat) * cos(toLat) * sin(deltaLng / 2).pow(2)
        return 2 * EARTH_RADIUS_METERS * asin(sqrt(haversine))
    }
}

class RiskScoreCalculator {

    fun compute(speedKmh: Double, gpsAccuracyMeters: Float?): Int {
        val speedFactor = (speedKmh / MAX_SPEED_KMH).coerceIn(0.0, 1.0)
        val accuracyFactor = when {
            gpsAccuracyMeters == null -> 0.0
            gpsAccuracyMeters > HIGH_ACCURACY_METERS -> 0.2
            gpsAccuracyMeters > MEDIUM_ACCURACY_METERS -> 0.1
            else -> 0.0
        }
        return (speedFactor * 100 + accuracyFactor * 100).toInt().coerceIn(0, 100)
    }

    companion object {
        const val MAX_SPEED_KMH = 120.0
        const val HIGH_ACCURACY_METERS = 100f
        const val MEDIUM_ACCURACY_METERS = 30f
    }
}

class AccidentDetector(
    private val decelerationThresholdKmhPerSecond: Double = DEFAULT_DECELERATION_THRESHOLD,
) {
    fun isHardDeceleration(
        previousSpeedKmh: Double,
        currentSpeedKmh: Double,
        elapsedSeconds: Double,
    ): Boolean {
        if (elapsedSeconds <= 0.0) return false
        val deceleration = (previousSpeedKmh - currentSpeedKmh) / elapsedSeconds
        return deceleration >= decelerationThresholdKmhPerSecond
    }

    companion object {
        const val DEFAULT_DECELERATION_THRESHOLD = 25.0
    }
}
