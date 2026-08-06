package com.motosos.driver.data.repository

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
import com.motosos.driver.domain.model.TripStatus
import com.motosos.driver.domain.model.UserResponse
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TripRepositoryImplTest {

    @Test
    fun `create trip exposes active trip and resets stats`() = runTest {
        val remote = FakeTripRemoteDataSource(trips = listOf(TripResponseDto("trip-1", "active", 1000L)))
        val repo = TripRepositoryImpl(remote)

        val created = repo.createTrip(location())

        assertEquals("trip-1", created.id)
        assertEquals(TripStatus.Active, created.status)
        assertEquals(created.id, repo.observeActiveTrip().first()?.id)
        assertEquals("trip-1", repo.observeTripStats().first().tripId)
        assertEquals(0.0, repo.observeTripStats().first().distanceMeters, 0.0)
        assertEquals(location().latitude, remote.lastCreateRequest?.latitude)
    }

    @Test
    fun `report incident without active trip fails`() = runTest {
        val repo = TripRepositoryImpl(FakeTripRemoteDataSource())

        try {
            repo.reportIncident(IncidentType.PossibleAccident, location())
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
        val repo = TripRepositoryImpl(remote)
        repo.createTrip(location())

        val incident = repo.reportIncident(IncidentType.PossibleAccident, location())

        assertEquals("inc-1", incident.id)
        assertEquals(IncidentSeverity.Critical, incident.severity)
        assertEquals("possible_accident", remote.lastReportRequest?.type)
        assertEquals("critical", remote.lastReportRequest?.severity)
        assertEquals("trip-1", remote.lastReportTripId)
        assertEquals(listOf(incident), repo.observeIncidents().first())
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
        val repo = TripRepositoryImpl(remote)
        repo.createTrip(location())
        repo.reportIncident(IncidentType.PossibleAccident, location())

        val resolved = repo.resolveIncident("inc-1", UserResponse.NeedHelp)

        assertEquals(UserResponse.NeedHelp, resolved.userResponse)
        assertEquals("need_help", remote.lastResolveRequest?.response)
        assertEquals(1, repo.observeIncidents().first().size)
        assertEquals(UserResponse.NeedHelp, repo.observeIncidents().first().first().userResponse)
    }

    @Test
    fun `finalize trip sends stats and clears active trip`() = runTest {
        val remote = FakeTripRemoteDataSource(
            trips = listOf(
                TripResponseDto("trip-1", "active", 1000L),
                TripResponseDto("trip-1", "finished", 1000L, finishedAt = 9000L, distanceMeters = 123.0),
            ),
        )
        val repo = TripRepositoryImpl(remote)
        repo.createTrip(location())
        repo.publishTripStats(com.motosos.driver.domain.model.TripStats(distanceMeters = 123.0))

        val finished = repo.finalizeTrip(location())

        assertEquals(TripStatus.Finished, finished?.status)
        assertEquals(123.0, remote.lastFinalizeRequest?.distanceMeters ?: -1.0, 0.0)
        assertNull(repo.observeActiveTrip().first())
        assertEquals("trip-1", finished?.id)
    }

    @Test
    fun `publish stats keeps trip id and updates distance`() = runTest {
        val repo = TripRepositoryImpl(FakeTripRemoteDataSource())
        repo.createTrip(location())

        repo.publishTripStats(com.motosos.driver.domain.model.TripStats(distanceMeters = 500.0))

        assertEquals("trip-1", repo.observeTripStats().first().tripId)
        assertEquals(500.0, repo.observeTripStats().first().distanceMeters, 0.0)
    }

    @Test
    fun `observe trips maps remote finished trips`() = runTest {
        val remote = FakeTripRemoteDataSource(
            trips = listOf(
                TripResponseDto("trip-1", "active", 1000L),
                TripResponseDto("trip-2", "finished", 1000L, finishedAt = 5000L, distanceMeters = 50.0),
            ),
        )
        val repo = TripRepositoryImpl(remote)

        val trips = repo.observeTrips().first()

        assertEquals(2, trips.size)
        assertEquals(TripStatus.Active, trips[0].status)
        assertEquals(TripStatus.Finished, trips[1].status)
        assertEquals(50.0, trips[1].distanceMeters, 0.0)
    }

    private fun location() = Location(latitude = 19.4, longitude = -99.1, accuracyMeters = 5f)

    private class FakeTripRemoteDataSource(
        private val trips: List<TripResponseDto> = emptyList(),
        private val incidents: List<IncidentResponseDto> = emptyList(),
        private val resolvedIncidents: List<IncidentResponseDto> = emptyList(),
    ) : TripRemoteDataSource {
        var lastCreateRequest: CreateTripRequestDto? = null
        var lastFinalizeTripId: String? = null
        var lastFinalizeRequest: FinalizeTripRequestDto? = null
        var lastReportTripId: String? = null
        var lastReportRequest: ReportIncidentRequestDto? = null
        var lastResolveRequest: ResolveIncidentRequestDto? = null
        private val incidentPool = incidents.toMutableList()
        private val resolvedPool = resolvedIncidents.toMutableList()

        override suspend fun createTrip(request: CreateTripRequestDto): TripResponseDto {
            lastCreateRequest = request
            return trips.firstOrNull { it.status == "active" }
                ?: TripResponseDto("trip-1", "active", 1000L)
        }

        override suspend fun finalizeTrip(tripId: String, request: FinalizeTripRequestDto): TripResponseDto {
            lastFinalizeTripId = tripId
            lastFinalizeRequest = request
            return trips.firstOrNull { it.status == "finished" }
                ?: TripResponseDto("trip-1", "finished", 1000L, finishedAt = 9000L, distanceMeters = 123.0)
        }

        override suspend fun getTrips(): List<TripResponseDto> = trips

        override suspend fun reportIncident(tripId: String, request: ReportIncidentRequestDto): IncidentResponseDto {
            lastReportTripId = tripId
            lastReportRequest = request
            return incidentPool.removeAt(0)
        }

        override suspend fun resolveIncident(incidentId: String, request: ResolveIncidentRequestDto): IncidentResponseDto {
            lastResolveRequest = request
            return resolvedPool.removeAt(0)
        }
    }
}
