package com.motosos.driver.domain.repository

import com.motosos.driver.domain.model.Emergency
import com.motosos.driver.domain.model.Location
import kotlinx.coroutines.flow.Flow

interface EmergencyRepository {
    fun observeEmergency(): Flow<Emergency>
    suspend fun activateEmergency(location: Location?): Emergency
    suspend fun cancelEmergency(): Emergency
}
