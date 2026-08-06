package com.motosos.driver.domain.usecase

import com.motosos.driver.domain.repository.ContactRepository

class GetEmergencyContactsUseCase(
    private val repository: ContactRepository,
) {
    operator fun invoke() = repository.observeEmergencyContacts()
}
