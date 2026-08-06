package com.motosos.driver.data.repository

import com.motosos.driver.data.local.datasource.ContactLocalDataSource
import com.motosos.driver.data.local.mapper.toDomain
import com.motosos.driver.domain.repository.ContactRepository
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ContactRepositoryImpl @Inject constructor(
    private val localDataSource: ContactLocalDataSource,
) : ContactRepository {
    override fun observeEmergencyContacts() = localDataSource.observeContacts().map { contacts ->
        contacts.map { it.toDomain() }
    }
}
