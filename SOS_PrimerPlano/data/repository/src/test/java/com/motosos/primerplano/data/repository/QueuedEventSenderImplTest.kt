package com.motosos.driver.data.repository

import com.motosos.driver.data.network.datasource.TripRemoteDataSource
import com.motosos.driver.data.network.dto.CreateTripRequestDto
import com.motosos.driver.data.network.dto.FinalizeTripPayload
import com.motosos.driver.data.network.dto.FinalizeTripRequestDto
import com.motosos.driver.data.network.dto.IncidentCreatedPayload
import com.motosos.driver.data.network.dto.IncidentResponseDto
import com.motosos.driver.data.network.dto.ReportIncidentRequestDto
import com.motosos.driver.data.network.dto.ResolveIncidentRequestDto
import com.motosos.driver.data.network.dto.TripResponseDto
import com.motosos.driver.data.network.dto.TripStartedPayload
import com.motosos.driver.domain.offline.QueuedEventType
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QueuedEventSenderImplTest {

    private val json = Json

    @Test
    fun `trip started event calls create trip with payload`() = runTest {
        val remote = FakeTripRemoteDataSource()
        val sender = QueuedEventSenderImpl(remote)
        val payload = json.encodeToString(
            TripStartedPayload(
                tripId = "trip-1",
                startedAt = 1000L,
                latitude = 19.4,
                longitude = -99.1,
                accuracyMeters = 5f,
            ),
        )

        val result = sender.send("evt-1", QueuedEventType.TripStarted, payload)

        assertTrue(result)
        assertEquals(1000L, remote.lastCreateRequest?.startedAt)
        assertEquals(19.4, remote.lastCreateRequest?.latitude ?: 0.0, 0.0)
        assertEquals(5f, remote.lastCreateRequest?.accuracyMeters)
    }

    @Test
    fun `incident created event calls report incident with payload`() = runTest {
        val remote = FakeTripRemoteDataSource()
        val sender = QueuedEventSenderImpl(remote)
        val payload = json.encodeToString(
            IncidentCreatedPayload(
                incidentId = "inc-1",
                tripId = "trip-1",
                type = "critical",
                severity = "critical",
                timestamp = 2000L,
                latitude = 19.4,
                longitude = -99.1,
            ),
        )

        val result = sender.send("evt-2", QueuedEventType.IncidentCreated, payload)

        assertTrue(result)
        assertEquals("trip-1", remote.lastReportTripId)
        assertEquals("critical", remote.lastReportRequest?.type)
        assertEquals("critical", remote.lastReportRequest?.severity)
        assertEquals(2000L, remote.lastReportRequest?.occurredAt)
    }

    @Test
    fun `finalize trip event calls finalize trip with payload`() = runTest {
        val remote = FakeTripRemoteDataSource()
        val sender = QueuedEventSenderImpl(remote)
        val payload = json.encodeToString(
            FinalizeTripPayload(
                tripId = "trip-1",
                finishedAt = 9000L,
                distanceMeters = 250.0,
                durationSeconds = 600L,
                latitude = 19.4,
                longitude = -99.1,
                accuracyMeters = 5f,
            ),
        )

        val result = sender.send("evt-9", QueuedEventType.FinalizeTrip, payload)

        assertTrue(result)
        assertEquals("trip-1", remote.lastFinalizeTripId)
        assertEquals(9000L, remote.lastFinalizeRequest?.finishedAt)
        assertEquals(250.0, remote.lastFinalizeRequest?.distanceMeters ?: -1.0, 0.0)
        assertEquals(600L, remote.lastFinalizeRequest?.durationSeconds)
    }

    @Test
    fun `types without transport are not sent`() = runTest {
        val remote = FakeTripRemoteDataSource()
        val sender = QueuedEventSenderImpl(remote)

        assertFalse(sender.send("evt-3", QueuedEventType.LocationUpdate, "{}"))
        assertFalse(sender.send("evt-4", QueuedEventType.ReceiptConfirmed, "{}"))
        assertFalse(sender.send("evt-5", QueuedEventType.CaseClosed, "{}"))
        assertFalse(sender.send("evt-6", QueuedEventType.AlertCancelled, "{}"))
        assertNull(remote.lastCreateRequest)
        assertNull(remote.lastReportTripId)
    }

    @Test
    fun `malformed payload is treated as failure`() = runTest {
        val remote = FakeTripRemoteDataSource()
        val sender = QueuedEventSenderImpl(remote)

        val result = sender.send("evt-7", QueuedEventType.TripStarted, "no-es-json")

        assertFalse(result)
        assertNull(remote.lastCreateRequest)
    }

    @Test
    fun `network error is treated as failure`() = runTest {
        val remote = FakeTripRemoteDataSource(failRequests = true)
        val sender = QueuedEventSenderImpl(remote)
        val payload = json.encodeToString(TripStartedPayload(tripId = "trip-1", startedAt = 1000L))

        val result = sender.send("evt-8", QueuedEventType.TripStarted, payload)

        assertFalse(result)
    }

    private class FakeTripRemoteDataSource(
        private val failRequests: Boolean = false,
    ) : TripRemoteDataSource {
        var lastCreateRequest: CreateTripRequestDto? = null
        var lastReportTripId: String? = null
        var lastReportRequest: ReportIncidentRequestDto? = null
        var lastFinalizeTripId: String? = null
        var lastFinalizeRequest: FinalizeTripRequestDto? = null

        override suspend fun createTrip(request: CreateTripRequestDto): TripResponseDto {
            if (failRequests) error("sin red")
            lastCreateRequest = request
            return TripResponseDto("trip-1", "active", 1000L)
        }

        override suspend fun finalizeTrip(tripId: String, request: FinalizeTripRequestDto): TripResponseDto {
            if (failRequests) error("sin red")
            lastFinalizeTripId = tripId
            lastFinalizeRequest = request
            return TripResponseDto("trip-1", "finished", 1000L)
        }

        override suspend fun getTrips(): List<TripResponseDto> = emptyList()

        override suspend fun reportIncident(tripId: String, request: ReportIncidentRequestDto): IncidentResponseDto {
            if (failRequests) error("sin red")
            lastReportTripId = tripId
            lastReportRequest = request
            return IncidentResponseDto(
                id = "inc-1",
                tripId = tripId,
                type = request.type,
                severity = request.severity,
                status = "detected",
                occurredAt = request.occurredAt,
            )
        }

        override suspend fun resolveIncident(incidentId: String, request: ResolveIncidentRequestDto): IncidentResponseDto =
            IncidentResponseDto(
                id = incidentId,
                tripId = "trip-1",
                type = "possible_accident",
                severity = "critical",
                status = "confirmed",
                occurredAt = 2000L,
            )
    }
}
