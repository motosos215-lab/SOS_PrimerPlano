package com.motosos.driver.data.network.datasource

import com.motosos.driver.data.network.dto.CreateTripRequestDto
import com.motosos.driver.data.network.dto.FinalizeTripRequestDto
import com.motosos.driver.data.network.dto.IncidentResponseDto
import com.motosos.driver.data.network.dto.ReportIncidentRequestDto
import com.motosos.driver.data.network.dto.ResolveIncidentRequestDto
import com.motosos.driver.data.network.dto.TripResponseDto

interface TripRemoteDataSource {
    suspend fun createTrip(request: CreateTripRequestDto): TripResponseDto
    suspend fun finalizeTrip(tripId: String, request: FinalizeTripRequestDto): TripResponseDto
    suspend fun getTrips(): List<TripResponseDto>
    suspend fun reportIncident(tripId: String, request: ReportIncidentRequestDto): IncidentResponseDto
    suspend fun resolveIncident(incidentId: String, request: ResolveIncidentRequestDto): IncidentResponseDto
}
