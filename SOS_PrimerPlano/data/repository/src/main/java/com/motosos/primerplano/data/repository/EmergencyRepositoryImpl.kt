package com.motosos.driver.data.repository

import com.motosos.driver.data.network.datasource.EmergencyRemoteDataSource
import com.motosos.driver.data.repository.mapper.toDomain
import com.motosos.driver.data.repository.mapper.toRequestDto
import com.motosos.driver.domain.model.Emergency
import com.motosos.driver.domain.model.EmergencyStatus
import com.motosos.driver.domain.model.Location
import com.motosos.driver.domain.repository.EmergencyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EmergencyRepositoryImpl @Inject constructor(
    private val remoteDataSource: EmergencyRemoteDataSource,
) : EmergencyRepository {
    private val emergency = MutableStateFlow(Emergency("local-idle", EmergencyStatus.Idle, null))

    override fun observeEmergency(): Flow<Emergency> = emergency

    override suspend fun activateEmergency(location: Location?): Emergency {
        val activated = remoteDataSource.activateEmergency(location.toRequestDto()).toDomain(location)
        emergency.value = activated
        return activated
    }

    override suspend fun cancelEmergency(): Emergency {
        val cancelled = remoteDataSource.cancelEmergency().toDomain(emergency.value.location)
        emergency.value = cancelled
        return cancelled
    }
}
