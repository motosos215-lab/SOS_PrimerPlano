package com.motosos.driver.data.repository

import com.motosos.driver.domain.offline.IdempotencyPolicy
import com.motosos.driver.domain.offline.PayloadValidationResult
import com.motosos.driver.domain.offline.PayloadValidator
import com.motosos.driver.domain.offline.QueuedEvent
import com.motosos.driver.domain.offline.QueuedEventType
import com.motosos.driver.domain.offline.QueuedStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PayloadValidatorTest {

    @Test
    fun `valid trip started payload passes`() {
        val result = PayloadValidator.validate(
            QueuedEventType.TripStarted,
            mapOf("tripId" to "trip-1", "startedAt" to 1234L),
        )

        assertTrue(result is PayloadValidationResult.Valid)
    }

    @Test
    fun `missing field returns invalid with reason`() {
        val result = PayloadValidator.validate(
            QueuedEventType.IncidentCreated,
            mapOf("incidentId" to "inc-1", "type" to "crash"),
        )

        assertTrue(result is PayloadValidationResult.Invalid)
        val invalid = result as PayloadValidationResult.Invalid
        assertTrue(invalid.reasons.any { it.contains("severity") })
        assertTrue(invalid.reasons.any { it.contains("timestamp") })
    }

    @Test
    fun `null values count as missing`() {
        val result = PayloadValidator.validate(
            QueuedEventType.LocationUpdate,
            mapOf("tripId" to "trip-1", "lat" to null, "lng" to -99.1),
        )

        assertTrue(result is PayloadValidationResult.Invalid)
    }

    @Test
    fun `all event types are validated`() {
        QueuedEventType.entries.forEach { type ->
            assertTrue("Falta esquema para $type", PayloadValidator.requiresValidation(type))
        }
    }

    @Test
    fun `idempotency rejects duplicates`() {
        val existing = QueuedEvent(
            eventId = "evt-1",
            type = QueuedEventType.TripStarted,
            payload = "x",
            createdAt = 0L,
        )

        assertFalse(IdempotencyPolicy.shouldEnqueue(existing))
        assertTrue(IdempotencyPolicy.shouldEnqueue(null))
        assertFalse(IdempotencyPolicy.wasAlreadyProcessed(existing))
    }

    @Test
    fun `processed events are detected as sent`() {
        val sent = QueuedEvent(
            eventId = "evt-1",
            type = QueuedEventType.TripStarted,
            payload = "x",
            createdAt = 0L,
            status = QueuedStatus.Sent,
        )

        assertTrue(IdempotencyPolicy.wasAlreadyProcessed(sent))
        assertEquals(true, IdempotencyPolicy.hasPendingAttempt(sent) == false)
    }
}
