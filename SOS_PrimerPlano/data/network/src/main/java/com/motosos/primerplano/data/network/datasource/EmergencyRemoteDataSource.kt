package com.motosos.driver.data.network.datasource

import com.motosos.driver.data.network.dto.EmergencyRequestDto
import com.motosos.driver.data.network.dto.EmergencyResponseDto

interface EmergencyRemoteDataSource {
    suspend fun activateEmergency(request: EmergencyRequestDto): EmergencyResponseDto
    suspend fun cancelEmergency(): EmergencyResponseDto
}
