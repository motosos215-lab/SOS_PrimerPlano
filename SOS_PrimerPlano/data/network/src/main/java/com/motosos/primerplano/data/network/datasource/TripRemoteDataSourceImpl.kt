package com.motosos.driver.data.network.datasource

import com.motosos.driver.data.network.api.TripApi
import com.motosos.driver.data.network.dto.CreateTripRequestDto
import com.motosos.driver.data.network.dto.FinalizeTripRequestDto
import com.motosos.driver.data.network.dto.IncidentResponseDto
import com.motosos.driver.data.network.dto.ReportIncidentRequestDto
import com.motosos.driver.data.network.dto.ResolveIncidentRequestDto
import com.motosos.driver.data.network.dto.TripResponseDto
import javax.inject.Inject

class TripRemoteDataSourceImpl @Inject constructor(
    private val api: TripApi,
) : TripRemoteDataSource {

    override suspend fun createTrip(request: CreateTripRequestDto): TripResponseDto =
        api.createTrip(request)

    override suspend fun finalizeTrip(tripId: String, request: FinalizeTripRequestDto): TripResponseDto =
        api.finalizeTrip(tripId, request)

    override suspend fun getTrips(): List<TripResponseDto> = api.getTrips()

    override suspend fun reportIncident(tripId: String, request: ReportIncidentRequestDto): IncidentResponseDto =
        api.reportIncident(tripId, request)

    override suspend fun resolveIncident(incidentId: String, request: ResolveIncidentRequestDto): IncidentResponseDto =
        api.resolveIncident(incidentId, request)
}
