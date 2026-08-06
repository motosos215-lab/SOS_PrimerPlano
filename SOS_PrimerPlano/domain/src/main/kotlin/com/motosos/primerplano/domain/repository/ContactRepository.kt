package com.motosos.driver.domain.repository

import com.motosos.driver.domain.model.EmergencyContact
import kotlinx.coroutines.flow.Flow

interface ContactRepository {
    fun observeEmergencyContacts(): Flow<List<EmergencyContact>>
}
