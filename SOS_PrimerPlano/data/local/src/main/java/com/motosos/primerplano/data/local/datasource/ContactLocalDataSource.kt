package com.motosos.driver.data.local.datasource

import com.motosos.driver.data.local.model.EmergencyContactEntity
import kotlinx.coroutines.flow.Flow

interface ContactLocalDataSource {
    fun observeContacts(): Flow<List<EmergencyContactEntity>>
}
