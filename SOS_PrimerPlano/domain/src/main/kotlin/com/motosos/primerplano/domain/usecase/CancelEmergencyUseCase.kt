package com.motosos.driver.domain.usecase

import com.motosos.driver.domain.repository.EmergencyRepository

class CancelEmergencyUseCase(
    private val repository: EmergencyRepository,
) {
    suspend operator fun invoke() = repository.cancelEmergency()
}
