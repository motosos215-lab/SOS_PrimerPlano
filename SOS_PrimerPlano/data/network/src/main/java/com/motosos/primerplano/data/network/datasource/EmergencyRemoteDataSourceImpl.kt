package com.motosos.driver.data.network.datasource

import com.motosos.driver.data.network.api.EmergencyApi
import com.motosos.driver.data.network.dto.EmergencyRequestDto
import javax.inject.Inject

class EmergencyRemoteDataSourceImpl @Inject constructor(
    private val api: EmergencyApi,
) : EmergencyRemoteDataSource {
    override suspend fun activateEmergency(request: EmergencyRequestDto) = api.activateEmergency(request)
    override suspend fun cancelEmergency() = api.cancelEmergency()
}
