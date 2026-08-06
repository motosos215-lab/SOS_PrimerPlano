package com.motosos.driver.domain.trip

import com.motosos.driver.domain.model.Location
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TripStatsCalculatorTest {

    @Test
    fun `distanceMeters computes haversine distance between two points`() {
        val a = Location(19.4326, -99.1332, accuracyMeters = null)
        val b = Location(19.4336, -99.1332, accuracyMeters = null)

        val distance = GeoMath.distanceMeters(a, b)

        assertEquals(111.0, distance, 5.0)
    }

    @Test
    fun `distanceMeters is zero for identical points`() {
        val a = Location(19.4326, -99.1332, accuracyMeters = null)

        assertEquals(0.0, GeoMath.distanceMeters(a, a), 0.0001)
    }

    @Test
    fun `risk score increases with speed`() {
        val calculator = RiskScoreCalculator()

        val low = calculator.compute(speedKmh = 30.0, gpsAccuracyMeters = 5f)
        val high = calculator.compute(speedKmh = 110.0, gpsAccuracyMeters = 5f)

        assertTrue(low < high)
    }

    @Test
    fun `risk score is capped at 100`() {
        val calculator = RiskScoreCalculator()

        assertEquals(100, calculator.compute(speedKmh = 300.0, gpsAccuracyMeters = 5f))
    }

    @Test
    fun `risk score penalizes poor gps accuracy`() {
        val calculator = RiskScoreCalculator()

        val accurate = calculator.compute(speedKmh = 60.0, gpsAccuracyMeters = 5f)
        val poor = calculator.compute(speedKmh = 60.0, gpsAccuracyMeters = 200f)

        assertTrue(poor > accurate)
    }

    @Test
    fun `hard deceleration is detected above threshold`() {
        val detector = AccidentDetector()

        assertTrue(detector.isHardDeceleration(50.0, 10.0, elapsedSeconds = 1.0))
    }

    @Test
    fun `normal speed changes are not hard deceleration`() {
        val detector = AccidentDetector()

        assertFalse(detector.isHardDeceleration(50.0, 45.0, elapsedSeconds = 1.0))
    }

    @Test
    fun `invalid elapsed time never triggers detection`() {
        val detector = AccidentDetector()

        assertFalse(detector.isHardDeceleration(50.0, 0.0, elapsedSeconds = 0.0))
    }
}
