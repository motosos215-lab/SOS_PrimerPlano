package com.motosos.driver.data.repository

import com.motosos.driver.data.network.datasource.TripRemoteDataSource
import com.motosos.driver.data.network.dto.FinalizeTripPayload
import com.motosos.driver.data.network.dto.IncidentCreatedPayload
import com.motosos.driver.data.repository.mapper.toApiString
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
import com.motosos.driver.domain.model.TripStatus
import com.motosos.driver.domain.model.UserResponse
import com.motosos.driver.domain.offline.QueuedEventType
import com.motosos.driver.domain.repository.OfflineQueueRepository
import com.motosos.driver.domain.repository.TripRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TripRepositoryImpl @Inject constructor(
    private val remoteDataSource: TripRemoteDataSource,
    private val offlineQueueRepository: OfflineQueueRepository,
) : TripRepository {

    private val activeTrip = MutableStateFlow<Trip?>(null)
    private val tripStats = MutableStateFlow(TripStats())
    private val incidents = MutableStateFlow<List<Incident>>(emptyList())
    private val json = Json { ignoreUnknownKeys = true }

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
        val finishedAt = System.currentTimeMillis()
        return try {
            val finished = remoteDataSource.finalizeTrip(
                tripId = current.id,
                request = endLocation.toFinalizeTripRequest(
                    distanceMeters = stats.distanceMeters,
                    durationSeconds = stats.durationSeconds,
                    finishedAt = finishedAt,
                ),
            ).toDomain()
            clearActiveTrip()
            finished
        } catch (e: Exception) {
            queueFinalize(current, stats, endLocation, finishedAt)
        }
    }

    override suspend fun reportIncident(
        type: IncidentType,
        location: Location?,
        severity: IncidentSeverity,
    ): Incident {
        val current = activeTrip.value ?: error("No hay un viaje activo para reportar el incidente")
        val occurredAt = System.currentTimeMillis()
        return try {
            val incident = remoteDataSource.reportIncident(
                tripId = current.id,
                request = location.toReportIncidentRequest(
                    type = type,
                    severity = severity,
                    occurredAt = occurredAt,
                ),
            ).toDomain()
            incidents.update { it + incident }
            incident
        } catch (e: Exception) {
            queueIncident(current.id, type, severity, location, occurredAt)
        }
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

    private suspend fun queueIncident(
        tripId: String,
        type: IncidentType,
        severity: IncidentSeverity,
        location: Location?,
        occurredAt: Long,
    ): Incident {
        val eventId = "inc-${System.currentTimeMillis()}"
        offlineQueueRepository.enqueue(
            eventId = eventId,
            type = QueuedEventType.IncidentCreated,
            plainPayload = json.encodeToString(
                IncidentCreatedPayload(
                    incidentId = eventId,
                    tripId = tripId,
                    type = type.toApiString(),
                    severity = severity.toApiString(),
                    timestamp = occurredAt,
                    latitude = location?.latitude,
                    longitude = location?.longitude,
                    accuracyMeters = location?.accuracyMeters,
                ),
            ),
        )
        val local = Incident(
            id = eventId,
            tripId = tripId,
            type = type,
            severity = severity,
            location = location,
            occurredAt = occurredAt,
        )
        incidents.update { it + local }
        return local
    }

    private suspend fun queueFinalize(
        trip: Trip,
        stats: TripStats,
        endLocation: Location?,
        finishedAt: Long,
    ): Trip {
        val eventId = "fin-${System.currentTimeMillis()}"
        offlineQueueRepository.enqueue(
            eventId = eventId,
            type = QueuedEventType.FinalizeTrip,
            plainPayload = json.encodeToString(
                FinalizeTripPayload(
                    tripId = trip.id,
                    finishedAt = finishedAt,
                    distanceMeters = stats.distanceMeters,
                    durationSeconds = stats.durationSeconds,
                    latitude = endLocation?.latitude,
                    longitude = endLocation?.longitude,
                    accuracyMeters = endLocation?.accuracyMeters,
                ),
            ),
        )
        val finished = trip.copy(
            finishedAt = finishedAt,
            distanceMeters = stats.distanceMeters,
            status = TripStatus.Finished,
        )
        clearActiveTrip()
        return finished
    }

    private fun clearActiveTrip() {
        activeTrip.value = null
        tripStats.value = TripStats()
    }
}
