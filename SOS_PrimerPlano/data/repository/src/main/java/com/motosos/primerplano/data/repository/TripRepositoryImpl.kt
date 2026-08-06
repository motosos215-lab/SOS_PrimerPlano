package com.motosos.driver.data.repository

import com.motosos.driver.data.network.datasource.TripRemoteDataSource
import com.motosos.driver.data.repository.mapper.toCreateTripRequest
import com.motosos.driver.data.repository.mapper.toDomain
import com.motosos.driver.data.repository.mapper.toFinalizeTripRequest
import com.motosos.driver.data.repository.mapper.toReportIncidentRequest
import com.motosos.driver.data.repository.mapper.toResolveIncidentRequest
import com.motosos.driver.domain.model.Incident
import com.motosos.driver.domain.model.IncidentSeverity
import com.motosos.driver.domain.model.IncidentType
import com.motosos.driver.domain.model.Location
import com.motosos.driver.domain.model.Trip
import com.motosos.driver.domain.model.TripStats
import com.motosos.driver.domain.model.UserResponse
import com.motosos.driver.domain.repository.TripRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TripRepositoryImpl @Inject constructor(
    private val remoteDataSource: TripRemoteDataSource,
) : TripRepository {

    private val activeTrip = MutableStateFlow<Trip?>(null)
    private val tripStats = MutableStateFlow(TripStats())
    private val incidents = MutableStateFlow<List<Incident>>(emptyList())

    override fun observeActiveTrip(): Flow<Trip?> = activeTrip

    override fun observeTripStats(): Flow<TripStats> = tripStats

    override fun observeIncidents(): Flow<List<Incident>> = incidents

    override fun observeTrips(): Flow<List<Trip>> = flow {
        emit(remoteDataSource.getTrips().map { it.toDomain() })
    }

    override suspend fun createTrip(startLocation: Location?): Trip {
        val created = remoteDataSource.createTrip(
            startLocation.toCreateTripRequest(startedAt = System.currentTimeMillis()),
        ).toDomain()
        activeTrip.value = created
        tripStats.update { it.copy(tripId = created.id, distanceMeters = 0.0) }
        return created
    }

    override suspend fun finalizeTrip(endLocation: Location?): Trip? {
        val current = activeTrip.value ?: return null
        val stats = tripStats.value
        val finished = remoteDataSource.finalizeTrip(
            tripId = current.id,
            request = endLocation.toFinalizeTripRequest(
                distanceMeters = stats.distanceMeters,
                durationSeconds = stats.durationSeconds,
                finishedAt = System.currentTimeMillis(),
            ),
        ).toDomain()
        activeTrip.value = null
        tripStats.value = TripStats()
        return finished
    }

    override suspend fun reportIncident(
        type: IncidentType,
        location: Location?,
        severity: IncidentSeverity,
    ): Incident {
        val current = activeTrip.value ?: error("No hay un viaje activo para reportar el incidente")
        val incident = remoteDataSource.reportIncident(
            tripId = current.id,
            request = location.toReportIncidentRequest(
                type = type,
                severity = severity,
                occurredAt = System.currentTimeMillis(),
            ),
        ).toDomain()
        incidents.update { it + incident }
        return incident
    }

    override suspend fun resolveIncident(incidentId: String, response: UserResponse): Incident {
        val resolved = remoteDataSource.resolveIncident(
            incidentId = incidentId,
            request = response.toResolveIncidentRequest(),
        ).toDomain()
        incidents.update { list ->
            list.map { if (it.id == incidentId) resolved else it }
        }
        return resolved
    }

    override fun publishTripStats(stats: TripStats) {
        tripStats.update { current ->
            stats.copy(
                tripId = current.tripId,
                distanceMeters = stats.distanceMeters,
            )
        }
    }
}
