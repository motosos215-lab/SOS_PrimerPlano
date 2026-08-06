package com.motosos.driver.data.repository

import com.motosos.driver.core.security.crypto.CryptoManager
import com.motosos.driver.core.security.crypto.EncryptionResult
import com.motosos.driver.data.network.datasource.TripRemoteDataSource
import com.motosos.driver.data.network.dto.CreateTripRequestDto
import com.motosos.driver.data.network.dto.FinalizeTripRequestDto
import com.motosos.driver.data.network.dto.IncidentResponseDto
import com.motosos.driver.data.network.dto.ReportIncidentRequestDto
import com.motosos.driver.data.network.dto.ResolveIncidentRequestDto
import com.motosos.driver.data.network.dto.TripResponseDto
import com.motosos.driver.domain.model.IncidentSeverity
import com.motosos.driver.domain.model.IncidentType
import com.motosos.driver.domain.model.Location
import com.motosos.driver.domain.model.TripStats
import com.motosos.driver.domain.model.TripStatus
import com.motosos.driver.domain.model.UserResponse
import com.motosos.driver.domain.offline.QueuedEventType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TripRepositoryImplTest {

    @Test
    fun `create trip exposes active trip and resets stats`() = runTest {
        val remote = FakeTripRemoteDataSource(trips = listOf(TripResponseDto("trip-1", "active", 1000L)))
        val harness = harness(remote)

        val created = harness.repo.createTrip(location())

        assertEquals("trip-1", created.id)
        assertEquals(TripStatus.Active, created.status)
        assertEquals(created.id, harness.repo.observeActiveTrip().first()?.id)
        assertEquals("trip-1", harness.repo.observeTripStats().first().tripId)
        assertEquals(0.0, harness.repo.observeTripStats().first().distanceMeters, 0.0)
        assertEquals(location().latitude, remote.lastCreateRequest?.latitude)
    }

    @Test
    fun `report incident without active trip fails`() = runTest {
        val harness = harness(FakeTripRemoteDataSource())

        try {
            harness.repo.reportIncident(IncidentType.PossibleAccident, location())
            org.junit.Assert.fail("deberia lanzar IllegalStateException")
        } catch (e: IllegalStateException) {
            // esperado
        }
    }

    @Test
    fun `report incident sends critical severity and adds to stream`() = runTest {
        val remote = FakeTripRemoteDataSource(
            incidents = listOf(
                IncidentResponseDto(
                    id = "inc-1",
                    tripId = "trip-1",
                    type = "possible_accident",
                    severity = "critical",
                    status = "detected",
                    occurredAt = 2000L,
                ),
            ),
        )
        val harness = harness(remote)
        harness.repo.createTrip(location())

        val incident = harness.repo.reportIncident(IncidentType.PossibleAccident, location())

        assertEquals("inc-1", incident.id)
        assertEquals(IncidentSeverity.Critical, incident.severity)
        assertEquals("possible_accident", remote.lastReportRequest?.type)
        assertEquals("critical", remote.lastReportRequest?.severity)
        assertEquals("trip-1", remote.lastReportTripId)
        assertEquals(listOf(incident), harness.repo.observeIncidents().first())
        assertEquals(0, harness.queue.size())
    }

    @Test
    fun `report incident queues a local incident when remote is down`() = runTest {
        val remote = FakeTripRemoteDataSource()
        val harness = harness(remote)
        harness.repo.createTrip(location())
        remote.failRequests = true

        val incident = harness.repo.reportIncident(IncidentType.PossibleAccident, location())

        assertTrue(incident.id.startsWith("inc-"))
        assertEquals(IncidentType.PossibleAccident, incident.type)
        assertEquals(IncidentSeverity.Critical, incident.severity)
        assertEquals(location(), incident.location)
        assertEquals(1, harness.repo.observeIncidents().first().size)
        val queued = harness.queue.observeAll().first().first()
        assertEquals(QueuedEventType.IncidentCreated, queued.type)
    }

    @Test
    fun `resolve incident replaces the matching incident in stream`() = runTest {
        val remote = FakeTripRemoteDataSource(
            incidents = listOf(
                IncidentResponseDto(
                    id = "inc-1",
                    tripId = "trip-1",
                    type = "possible_accident",
                    severity = "critical",
                    status = "detected",
                    occurredAt = 2000L,
                ),
            ),
            resolvedIncidents = listOf(
                IncidentResponseDto(
                    id = "inc-1",
                    tripId = "trip-1",
                    type = "possible_accident",
                    severity = "critical",
                    status = "confirmed",
                    response = "need_help",
                    occurredAt = 2000L,
                ),
            ),
        )
        val harness = harness(remote)
        harness.repo.createTrip(location())
        harness.repo.reportIncident(IncidentType.PossibleAccident, location())

        val resolved = harness.repo.resolveIncident("inc-1", UserResponse.NeedHelp)

        assertEquals(UserResponse.NeedHelp, resolved.userResponse)
        assertEquals("need_help", remote.lastResolveRequest?.response)
        assertEquals(1, harness.repo.observeIncidents().first().size)
        assertEquals(UserResponse.NeedHelp, harness.repo.observeIncidents().first().first().userResponse)
    }

    @Test
    fun `finalize trip sends stats and clears active trip`() = runTest {
        val remote = FakeTripRemoteDataSource(
            trips = listOf(
                TripResponseDto("trip-1", "active", 1000L),
                TripResponseDto("trip-1", "finished", 1000L, finishedAt = 9000L, distanceMeters = 123.0),
            ),
        )
        val harness = harness(remote)
        harness.repo.createTrip(location())
        harness.repo.publishTripStats(TripStats(distanceMeters = 123.0))

        val finished = harness.repo.finalizeTrip(location())

        assertEquals(TripStatus.Finished, finished?.status)
        assertEquals(123.0, remote.lastFinalizeRequest?.distanceMeters ?: -1.0, 0.0)
        assertNull(harness.repo.observeActiveTrip().first())
        assertEquals("trip-1", finished?.id)
        assertEquals(0, harness.queue.size())
    }

    @Test
    fun `finalize trip queues and clears active trip when remote is down`() = runTest {
        val remote = FakeTripRemoteDataSource()
        val harness = harness(remote)
        harness.repo.createTrip(location())
        harness.repo.publishTripStats(TripStats(distanceMeters = 123.0))
        remote.failRequests = true

        val finished = harness.repo.finalizeTrip(location())

        assertEquals(TripStatus.Finished, finished?.status)
        assertEquals(123.0, finished?.distanceMeters)
        assertNull(harness.repo.observeActiveTrip().first())
        val queued = harness.queue.observeAll().first().first()
        assertEquals(QueuedEventType.FinalizeTrip, queued.type)
    }

    @Test
    fun `publish stats keeps trip id and updates distance`() = runTest {
        val harness = harness(FakeTripRemoteDataSource())
        harness.repo.createTrip(location())

        harness.repo.publishTripStats(TripStats(distanceMeters = 500.0))

        assertEquals("trip-1", harness.repo.observeTripStats().first().tripId)
        assertEquals(500.0, harness.repo.observeTripStats().first().distanceMeters, 0.0)
    }

    @Test
    fun `observe trips maps remote finished trips`() = runTest {
        val remote = FakeTripRemoteDataSource(
            trips = listOf(
                TripResponseDto("trip-1", "active", 1000L),
                TripResponseDto("trip-2", "finished", 1000L, finishedAt = 5000L, distanceMeters = 50.0),
            ),
        )
        val harness = harness(remote)

        val trips = harness.repo.observeTrips().first()

        assertEquals(2, trips.size)
        assertEquals(TripStatus.Active, trips[0].status)
        assertEquals(TripStatus.Finished, trips[1].status)
        assertEquals(50.0, trips[1].distanceMeters, 0.0)
    }

    private fun location() = Location(latitude = 19.4, longitude = -99.1, accuracyMeters = 5f)

    private fun harness(remote: FakeTripRemoteDataSource): Harness {
        val queue = OfflineQueueRepositoryImpl(FakeCryptoManager())
        return Harness(repo = TripRepositoryImpl(remote, queue), queue = queue)
    }

    private class Harness(
        val repo: TripRepositoryImpl,
        val queue: OfflineQueueRepositoryImpl,
    )

    private class FakeCryptoManager : CryptoManager {
        override suspend fun encrypt(plainText: String): EncryptionResult =
            EncryptionResult(cipherText = plainText.reversed(), initializationVector = "iv-1")

        override suspend fun decrypt(result: EncryptionResult): String =
            result.cipherText.reversed()
    }

    private class FakeTripRemoteDataSource(
        private val trips: List<TripResponseDto> = emptyList(),
        private val incidents: List<IncidentResponseDto> = emptyList(),
        private val resolvedIncidents: List<IncidentResponseDto> = emptyList(),
    ) : TripRemoteDataSource {
        var failRequests: Boolean = false
        var lastCreateRequest: CreateTripRequestDto? = null
        var lastFinalizeTripId: String? = null
        var lastFinalizeRequest: FinalizeTripRequestDto? = null
        var lastReportTripId: String? = null
        var lastReportRequest: ReportIncidentRequestDto? = null
        var lastResolveRequest: ResolveIncidentRequestDto? = null
        private val incidentPool = incidents.toMutableList()
        private val resolvedPool = resolvedIncidents.toMutableList()

        override suspend fun createTrip(request: CreateTripRequestDto): TripResponseDto {
            if (failRequests) error("sin red")
            lastCreateRequest = request
            return trips.firstOrNull { it.status == "active" }
                ?: TripResponseDto("trip-1", "active", 1000L)
        }

        override suspend fun finalizeTrip(tripId: String, request: FinalizeTripRequestDto): TripResponseDto {
            if (failRequests) error("sin red")
            lastFinalizeTripId = tripId
            lastFinalizeRequest = request
            return trips.firstOrNull { it.status == "finished" }
                ?: TripResponseDto("trip-1", "finished", 1000L, finishedAt = 9000L, distanceMeters = 123.0)
        }

        override suspend fun getTrips(): List<TripResponseDto> = trips

        override suspend fun reportIncident(tripId: String, request: ReportIncidentRequestDto): IncidentResponseDto {
            if (failRequests) error("sin red")
            lastReportTripId = tripId
            lastReportRequest = request
            return incidentPool.removeAt(0)
        }

        override suspend fun resolveIncident(incidentId: String, request: ResolveIncidentRequestDto): IncidentResponseDto {
            if (failRequests) error("sin red")
            lastResolveRequest = request
            return resolvedPool.removeAt(0)
        }
    }
}
