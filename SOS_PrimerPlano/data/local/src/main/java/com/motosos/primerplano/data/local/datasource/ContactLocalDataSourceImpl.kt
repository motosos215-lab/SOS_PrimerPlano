package com.motosos.driver.data.local.datasource

import com.motosos.driver.data.local.model.EmergencyContactEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class ContactLocalDataSourceImpl @Inject constructor() : ContactLocalDataSource {
    override fun observeContacts(): Flow<List<EmergencyContactEntity>> = flowOf(emptyList())
}
