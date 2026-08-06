package com.motosos.driver.domain.repository

import com.motosos.driver.domain.model.Incident
import com.motosos.driver.domain.model.IncidentSeverity
import com.motosos.driver.domain.model.IncidentType
import com.motosos.driver.domain.model.Location
import com.motosos.driver.domain.model.Trip
import com.motosos.driver.domain.model.TripStats
import com.motosos.driver.domain.model.UserResponse
import kotlinx.coroutines.flow.Flow

interface TripRepository {
    fun observeActiveTrip(): Flow<Trip?>
    fun observeTripStats(): Flow<TripStats>
    fun observeIncidents(): Flow<List<Incident>>
    fun observeTrips(): Flow<List<Trip>>

    suspend fun createTrip(startLocation: Location?): Trip
    suspend fun finalizeTrip(endLocation: Location?): Trip?
    suspend fun reportIncident(
        type: IncidentType,
        location: Location?,
        severity: IncidentSeverity = IncidentSeverity.Critical,
    ): Incident
    suspend fun resolveIncident(incidentId: String, response: UserResponse): Incident

    fun publishTripStats(stats: TripStats)
}
