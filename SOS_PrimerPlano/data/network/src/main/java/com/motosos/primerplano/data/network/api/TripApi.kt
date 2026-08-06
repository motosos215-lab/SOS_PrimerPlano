package com.motosos.driver.data.network.api

import com.motosos.driver.data.network.dto.CreateTripRequestDto
import com.motosos.driver.data.network.dto.FinalizeTripRequestDto
import com.motosos.driver.data.network.dto.IncidentResponseDto
import com.motosos.driver.data.network.dto.ReportIncidentRequestDto
import com.motosos.driver.data.network.dto.ResolveIncidentRequestDto
import com.motosos.driver.data.network.dto.TripResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface TripApi {
    @POST("trips")
    suspend fun createTrip(@Body request: CreateTripRequestDto): TripResponseDto

    @POST("trips/{tripId}/finalize")
    suspend fun finalizeTrip(
        @Path("tripId") tripId: String,
        @Body request: FinalizeTripRequestDto,
    ): TripResponseDto

    @GET("trips")
    suspend fun getTrips(): List<TripResponseDto>

    @POST("trips/{tripId}/incidents")
    suspend fun reportIncident(
        @Path("tripId") tripId: String,
        @Body request: ReportIncidentRequestDto,
    ): IncidentResponseDto

    @POST("incidents/{incidentId}/resolve")
    suspend fun resolveIncident(
        @Path("incidentId") incidentId: String,
        @Body request: ResolveIncidentRequestDto,
    ): IncidentResponseDto
}
