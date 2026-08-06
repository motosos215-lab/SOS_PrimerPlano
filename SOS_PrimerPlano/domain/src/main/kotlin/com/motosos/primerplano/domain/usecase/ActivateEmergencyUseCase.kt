package com.motosos.driver.domain.usecase

import com.motosos.driver.domain.model.Location
import com.motosos.driver.domain.repository.EmergencyRepository

class ActivateEmergencyUseCase(
    private val repository: EmergencyRepository,
) {
    suspend operator fun invoke(location: Location?) = repository.activateEmergency(location)
}
