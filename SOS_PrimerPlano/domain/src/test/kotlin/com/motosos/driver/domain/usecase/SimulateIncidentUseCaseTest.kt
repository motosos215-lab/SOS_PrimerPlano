package com.motosos.driver.domain.usecase

import com.motosos.driver.domain.model.Incident
import com.motosos.driver.domain.model.IncidentSeverity
import com.motosos.driver.domain.model.IncidentStatus
import com.motosos.driver.domain.model.IncidentType
import com.motosos.driver.domain.model.Location
import com.motosos.driver.domain.model.Trip
import com.motosos.driver.domain.model.TripStatus
import com.motosos.driver.domain.model.TripStats
import com.motosos.driver.domain.model.UserResponse
import com.motosos.driver.domain.repository.TripRepository
import com.motosos.driver.domain.simulation.SimulationScenario
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SimulateIncidentUseCaseTest {

    @Test
    fun `creates trip when none is active`() = runTest {
        val repo = FakeTripRepository(activeTrip = null)
        val useCase = SimulateIncidentUseCase(repo)

        useCase(SimulationScenario.ManualSos, null)

        assertEquals(1, repo.createTripCalls)
        assertEquals(IncidentType.ManualSos, repo.reported?.type)
    }

    @Test
    fun `reuses the active trip when present`() = runTest {
        val repo = FakeTripRepository(activeTrip = Trip("trip-1", 1000L))
        val useCase = SimulateIncidentUseCase(repo)

        useCase(SimulationScenario.CriticalImpact, null)

        assertEquals(0, repo.createTripCalls)
        assertEquals("trip-1", repo.reportedTripId)
    }

    @Test
    fun `reports with the simulator severity`() = runTest {
        val repo = FakeTripRepository(activeTrip = Trip("trip-1", 1000L))
        val useCase = SimulateIncidentUseCase(repo)

        useCase(SimulationScenario.Pothole, null)
        useCase(SimulationScenario.FallWithImmobility, null)

        assertEquals(IncidentSeverity.Low, repo.severities[0])
        assertEquals(IncidentSeverity.Critical, repo.severities[1])
    }

    @Test
    fun `no response scenario auto resolves with need help`() = runTest {
        val repo = FakeTripRepository(activeTrip = Trip("trip-1", 1000L))
        val useCase = SimulateIncidentUseCase(repo)

        val incident = useCase(SimulationScenario.UserNoResponse, null)

        assertEquals(IncidentType.PossibleAccident, incident.type)
        assertEquals(UserResponse.NeedHelp, incident.userResponse)
        assertEquals(UserResponse.NeedHelp, repo.resolvedResponse)
        assertEquals(repo.reported?.id, repo.resolvedIncidentId)
    }

    @Test
    fun `false alarm scenario auto resolves with im ok`() = runTest {
        val repo = FakeTripRepository(activeTrip = Trip("trip-1", 1000L))
        val useCase = SimulateIncidentUseCase(repo)

        val incident = useCase(SimulationScenario.FalseAlarm, null)

        assertEquals(UserResponse.ImOk, incident.userResponse)
        assertEquals(UserResponse.ImOk, repo.resolvedResponse)
    }

    @Test
    fun `critical impact scenario stays detected without resolution`() = runTest {
        val repo = FakeTripRepository(activeTrip = Trip("trip-1", 1000L))
        val useCase = SimulateIncidentUseCase(repo)

        val incident = useCase(SimulationScenario.CriticalImpact, null)

        assertEquals(IncidentStatus.Detected, incident.status)
        assertEquals(UserResponse.None, incident.userResponse)
        assertEquals(0, repo.resolveCalls)
    }

    @Test
    fun `sends the given location to the incident`() = runTest {
        val repo = FakeTripRepository(activeTrip = Trip("trip-1", 1000L))
        val useCase = SimulateIncidentUseCase(repo)
        val location = Location(latitude = 19.4, longitude = -99.1, accuracyMeters = 5f)

        useCase(SimulationScenario.HardBraking, location)

        assertEquals(location, repo.reportedLocation)
    }

    private class FakeTripRepository(
        activeTrip: Trip?,
    ) : TripRepository {
        val active = MutableStateFlow(activeTrip)
        var createTripCalls = 0
        var reported: Incident? = null
        var reportedTripId: String? = null
        var reportedLocation: Location? = null
        var severities = mutableListOf<IncidentSeverity>()
        var resolvedIncidentId: String? = null
        var resolvedResponse: UserResponse? = null
        var resolveCalls = 0

        override fun observeActiveTrip(): Flow<Trip?> = active

        override fun observeTripStats(): Flow<TripStats> = MutableStateFlow(TripStats())

        override fun observeIncidents(): Flow<List<Incident>> = MutableStateFlow(emptyList())

        override fun observeTrips(): Flow<List<Trip>> = MutableStateFlow(emptyList())

        override suspend fun createTrip(startLocation: Location?): Trip {
            createTripCalls++
            return Trip("trip-${createTripCalls}", 1000L).also { active.value = it }
        }

        override suspend fun finalizeTrip(endLocation: Location?): Trip? {
            active.value = null
            return null
        }

        override suspend fun reportIncident(
            type: IncidentType,
            location: Location?,
            severity: IncidentSeverity,
        ): Incident {
            reportedTripId = active.value?.id
            reportedLocation = location
            severities += severity
            return Incident(
                id = "inc-${severities.size}",
                tripId = active.value?.id ?: "trip-x",
                type = type,
                severity = severity,
                location = location,
                occurredAt = 2000L,
            ).also { reported = it }
        }

        override suspend fun resolveIncident(incidentId: String, response: UserResponse): Incident {
            resolveCalls++
            resolvedIncidentId = incidentId
            resolvedResponse = response
            return (reported ?: error("Sin incidente previo")).copy(
                status = IncidentStatus.Confirmed,
                userResponse = response,
            )
        }

        override fun publishTripStats(stats: TripStats) = Unit
    }
}
