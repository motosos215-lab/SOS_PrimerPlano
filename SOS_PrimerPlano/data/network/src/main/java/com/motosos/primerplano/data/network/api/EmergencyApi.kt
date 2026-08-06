package com.motosos.driver.data.network.api

import com.motosos.driver.data.network.dto.EmergencyRequestDto
import com.motosos.driver.data.network.dto.EmergencyResponseDto
import retrofit2.http.Body
import retrofit2.http.POST

interface EmergencyApi {
    @POST("emergencies")
    suspend fun activateEmergency(@Body request: EmergencyRequestDto): EmergencyResponseDto

    @POST("emergencies/cancel")
    suspend fun cancelEmergency(): EmergencyResponseDto
}
